package com.adobe.dva.reviewportal.service;

import com.adobe.dva.reviewportal.model.*;
import com.adobe.dva.reviewportal.repository.VideoAssetRepository;
import com.adobe.dva.reviewportal.repository.WorkflowTaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class WorkflowService {

    private static final Logger log = LoggerFactory.getLogger(WorkflowService.class);

    private final VideoAssetRepository assetRepository;
    private final WorkflowTaskRepository taskRepository;
    private final StorageService storageService;
    
    private final String uploadDir = "uploads";

    public WorkflowService(VideoAssetRepository assetRepository, WorkflowTaskRepository taskRepository, StorageService storageService) {
        this.assetRepository = assetRepository;
        this.taskRepository = taskRepository;
        this.storageService = storageService;
    }

    @Async
    @Transactional
    public void executeIngestWorkflow(Long assetId, String originalFileKey) {
        log.info("Starting ingest workflow for asset ID: {}, file: {}", assetId, originalFileKey);

        VideoAsset asset = assetRepository.findById(assetId).orElse(null);
        if (asset == null) {
            log.error("Asset not found for ID: {}", assetId);
            return;
        }

        // 1. Update Asset Status to PROCESSING
        asset.setStatus(AssetStatus.PROCESSING);
        assetRepository.save(asset);

        // 2. Initialize tasks
        List<WorkflowTask> tasks = new ArrayList<>();
        tasks.add(createInitialTask(asset, TaskType.THUMBNAIL_EXTRACTION));
        tasks.add(createInitialTask(asset, TaskType.PROXY_GENERATION));
        tasks.add(createInitialTask(asset, TaskType.AUDIO_TRANSCRIPTION));

        boolean workflowFailed = false;

        // 3. Execute tasks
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
                log.error("Task {} failed: {}", task.getType(), e.getMessage());
                workflowFailed = true;
            }
        }

        // 4. Finalize
        if (workflowFailed) {
            asset.setStatus(AssetStatus.FAILED);
        } else {
            asset.setStatus(AssetStatus.READY);
        }
        assetRepository.save(asset);
        log.info("Workflow completed for asset ID: {}. Success: {}", assetId, !workflowFailed);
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

        String inputFilePath = Paths.get(uploadDir, originalFileKey).toString();

        try {
            if (task.getType() == TaskType.THUMBNAIL_EXTRACTION) {
                String thumbKey = "thumb_" + originalFileKey + ".jpg";
                String outputFilePath = Paths.get(uploadDir, thumbKey).toString();
                
                // ffmpeg -i input.mp4 -ss 00:00:01.000 -vframes 1 output.jpg
                ProcessBuilder pb = new ProcessBuilder("ffmpeg", "-y", "-i", inputFilePath, "-ss", "00:00:01.000", "-vframes", "1", outputFilePath);
                Process process = pb.start();
                process.waitFor();
                
                if (process.exitValue() == 0) {
                    asset.setThumbnailUrl("http://localhost:8080/uploads/" + thumbKey);
                    assetRepository.save(asset);
                } else {
                    throw new RuntimeException("FFmpeg thumbnail extraction failed");
                }
                
            } else if (task.getType() == TaskType.PROXY_GENERATION) {
                String proxyKey = "proxy_" + originalFileKey;
                String outputFilePath = Paths.get(uploadDir, proxyKey).toString();
                
                // For a 1-day project, we just do a fast copy or simple scale to avoid 10 min transcodes.
                // -c copy is instantaneous, but to prove we can transcode: -vf scale=-2:720 -preset ultrafast
                ProcessBuilder pb = new ProcessBuilder("ffmpeg", "-y", "-i", inputFilePath, "-vf", "scale=-2:720", "-c:v", "libx264", "-preset", "ultrafast", "-crf", "28", "-c:a", "aac", outputFilePath);
                Process process = pb.start();
                process.waitFor();
                
                if (process.exitValue() == 0) {
                    asset.setVideoUrl("http://localhost:8080/uploads/" + proxyKey);
                    assetRepository.save(asset);
                } else {
                    throw new RuntimeException("FFmpeg proxy generation failed");
                }
                
            } else if (task.getType() == TaskType.AUDIO_TRANSCRIPTION) {
                // We keep this as simulated since we aren't calling AWS Transcribe yet.
                Thread.sleep(2000);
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
