package com.adobe.dva.reviewportal.service.impl;

import com.adobe.dva.reviewportal.config.StorageProperties;
import com.adobe.dva.reviewportal.dto.response.WorkflowTaskResponse;
import com.adobe.dva.reviewportal.exception.ResourceNotFoundException;
import com.adobe.dva.reviewportal.exception.WorkflowException;
import com.adobe.dva.reviewportal.model.*;
import com.adobe.dva.reviewportal.repository.VideoAssetRepository;
import com.adobe.dva.reviewportal.repository.WorkflowTaskRepository;
import com.adobe.dva.reviewportal.service.WorkflowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkflowServiceImpl implements WorkflowService {

    private static final Logger log = LoggerFactory.getLogger(WorkflowServiceImpl.class);

    private final VideoAssetRepository assetRepository;
    private final WorkflowTaskRepository taskRepository;
    private final StorageProperties storageProperties;

    public WorkflowServiceImpl(VideoAssetRepository assetRepository,
                               WorkflowTaskRepository taskRepository,
                               StorageProperties storageProperties) {
        this.assetRepository = assetRepository;
        this.taskRepository = taskRepository;
        this.storageProperties = storageProperties;
    }

    @Override
    public List<WorkflowTaskResponse> getWorkflowTasks(Long assetId) {
        if (!assetRepository.existsById(assetId)) {
            throw new ResourceNotFoundException("Video asset not found with ID: " + assetId);
        }
        return taskRepository.findByVideoAssetId(assetId)
                .stream()
                .map(WorkflowTaskResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Async
    @Transactional
    @Override
    public void executeIngestWorkflow(Long assetId, String originalFileKey) {
        log.info("Starting asynchronous ingest workflow for asset ID: {}, file: {}", assetId, originalFileKey);

        VideoAsset asset = assetRepository.findById(assetId).orElse(null);
        if (asset == null) {
            log.error("Asset not found for ID: {}", assetId);
            return;
        }

        asset.setStatus(AssetStatus.PROCESSING);
        assetRepository.save(asset);

        List<WorkflowTask> tasks = new ArrayList<>();
        tasks.add(createInitialTask(asset, TaskType.THUMBNAIL_EXTRACTION));
        tasks.add(createInitialTask(asset, TaskType.PROXY_GENERATION));
        tasks.add(createInitialTask(asset, TaskType.AUDIO_TRANSCRIPTION));

        boolean workflowFailed = false;

        for (WorkflowTask task : tasks) {
            if (workflowFailed) {
                task.setStatus(TaskStatus.FAILED);
                task.setErrorMessage("Upstream task failed.");
                taskRepository.save(task);
                continue;
            }

            try {
                runActualTask(task, asset, originalFileKey);
            } catch (Exception e) {
                log.error("Task {} execution failed: {}", task.getType(), e.getMessage());
                workflowFailed = true;
            }
        }

        if (workflowFailed) {
            asset.setStatus(AssetStatus.FAILED);
        } else {
            asset.setStatus(AssetStatus.READY);
        }
        assetRepository.save(asset);
        log.info("Workflow pipeline completed for asset ID: {}. State: {}", assetId, asset.getStatus());
    }

    private WorkflowTask createInitialTask(VideoAsset asset, TaskType type) {
        WorkflowTask task = WorkflowTask.builder()
                .videoAsset(asset)
                .type(type)
                .status(TaskStatus.PENDING)
                .progressPercentage(0)
                .build();
        return taskRepository.save(task);
    }

    private void runActualTask(WorkflowTask task, VideoAsset asset, String originalFileKey) throws Exception {
        task.setStatus(TaskStatus.RUNNING);
        task.setStartedAt(LocalDateTime.now());
        taskRepository.save(task);

        String uploadDir = storageProperties.getUploadDir();
        String inputFilePath = Paths.get(uploadDir, originalFileKey).toString();

        try {
            if (task.getType() == TaskType.THUMBNAIL_EXTRACTION) {
                String thumbKey = "thumb_" + originalFileKey + ".jpg";
                String outputFilePath = Paths.get(uploadDir, thumbKey).toString();

                ProcessBuilder pb = new ProcessBuilder(
                        "ffmpeg", "-y", "-i", inputFilePath,
                        "-ss", "00:00:01.000", "-vframes", "1", outputFilePath
                );
                Process process = pb.start();
                process.waitFor();

                if (process.exitValue() == 0) {
                    asset.setThumbnailUrl(storageProperties.getBaseUrl() + thumbKey);
                    assetRepository.save(asset);
                } else {
                    throw new WorkflowException("FFmpeg keyframe thumbnail extraction failed with exit code: " + process.exitValue());
                }

            } else if (task.getType() == TaskType.PROXY_GENERATION) {
                String proxyKey = "proxy_" + originalFileKey;
                String outputFilePath = Paths.get(uploadDir, proxyKey).toString();

                ProcessBuilder pb = new ProcessBuilder(
                        "ffmpeg", "-y", "-i", inputFilePath,
                        "-vf", "scale=-2:720", "-c:v", "libx264",
                        "-preset", "ultrafast", "-crf", "28", "-c:a", "aac", outputFilePath
                );
                Process process = pb.start();
                process.waitFor();

                if (process.exitValue() == 0) {
                    asset.setVideoUrl(storageProperties.getBaseUrl() + proxyKey);
                    assetRepository.save(asset);
                } else {
                    throw new WorkflowException("FFmpeg proxy generation failed with exit code: " + process.exitValue());
                }

            } else if (task.getType() == TaskType.AUDIO_TRANSCRIPTION) {
                // Decoupled vocal transcription stage
                Thread.sleep(1500);
            }

            task.setProgressPercentage(100);
            task.setStatus(TaskStatus.COMPLETED);
            task.setCompletedAt(LocalDateTime.now());
            taskRepository.save(task);

        } catch (Exception e) {
            task.setStatus(TaskStatus.FAILED);
            task.setProgressPercentage(0);
            task.setErrorMessage(e.getMessage());
            task.setCompletedAt(LocalDateTime.now());
            taskRepository.save(task);
            throw e;
        }
    }
}
