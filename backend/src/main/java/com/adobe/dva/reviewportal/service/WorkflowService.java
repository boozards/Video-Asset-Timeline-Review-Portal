package com.adobe.dva.reviewportal.service;

import com.adobe.dva.reviewportal.model.*;
import com.adobe.dva.reviewportal.repository.VideoAssetRepository;
import com.adobe.dva.reviewportal.repository.WorkflowTaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class WorkflowService {

    private static final Logger log = LoggerFactory.getLogger(WorkflowService.class);

    private final VideoAssetRepository assetRepository;
    private final WorkflowTaskRepository taskRepository;

    // Standard constructor for dependency injection
    public WorkflowService(VideoAssetRepository assetRepository, WorkflowTaskRepository taskRepository) {
        this.assetRepository = assetRepository;
        this.taskRepository = taskRepository;
    }

    @Async
    @Transactional
    public void executeIngestWorkflow(Long assetId) {
        log.info("Starting ingest workflow for asset ID: {}", assetId);

        VideoAsset asset = assetRepository.findById(assetId).orElse(null);
        if (asset == null) {
            log.error("Asset not found for ID: {}", assetId);
            return;
        }

        // 1. Update Asset Status to PROCESSING
        asset.setStatus(AssetStatus.PROCESSING);
        assetRepository.save(asset);

        // 2. Initialize the three tasks
        List<WorkflowTask> tasks = new ArrayList<>();
        tasks.add(createInitialTask(asset, TaskType.THUMBNAIL_EXTRACTION));
        tasks.add(createInitialTask(asset, TaskType.PROXY_GENERATION));
        tasks.add(createInitialTask(asset, TaskType.AUDIO_TRANSCRIPTION));

        boolean workflowFailed = false;

        // 3. Execute tasks sequentially to simulate pipeline
        for (WorkflowTask task : tasks) {
            if (workflowFailed) {
                // If a previous step failed, mark remaining steps as FAILED due to upstream failure
                task.setStatus(TaskStatus.FAILED);
                task.setErrorMessage("Upstream task failed.");
                taskRepository.save(task);
                continue;
            }

            try {
                runTaskSimulation(task, asset.getDescription());
            } catch (Exception e) {
                log.error("Task {} failed: {}", task.getType(), e.getMessage());
                workflowFailed = true;
            }
        }

        // 4. Update asset state based on final status
        if (workflowFailed) {
            asset.setStatus(AssetStatus.FAILED);
        } else {
            asset.setStatus(AssetStatus.READY);
            // Assign a high-quality mock thumbnail upon completion
            if (asset.getThumbnailUrl() == null || asset.getThumbnailUrl().isEmpty()) {
                asset.setThumbnailUrl("https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=400&q=80"); // beautiful fallback gradient
            }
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

    private void runTaskSimulation(WorkflowTask task, String assetDescription) throws Exception {
        task.setStatus(TaskStatus.RUNNING);
        task.setStartedAt(LocalDateTime.now());
        taskRepository.save(task);

        int totalSteps = 5;
        long stepDurationMs = getStepDuration(task.getType());

        // Check if user requested mock failure for this asset
        boolean triggerFailure = assetDescription != null && 
                                  assetDescription.toLowerCase().contains("fail") && 
                                  task.getType() == TaskType.AUDIO_TRANSCRIPTION;

        for (int i = 1; i <= totalSteps; i++) {
            Thread.sleep(stepDurationMs);
            int progress = i * (100 / totalSteps);
            
            // Check for mock failure middle of transcription
            if (triggerFailure && i == 3) {
                task.setStatus(TaskStatus.FAILED);
                task.setProgressPercentage(progress);
                task.setErrorMessage("Cloud Transcriber node crashed (Mock Failure).");
                task.setCompletedAt(LocalDateTime.now());
                taskRepository.save(task);
                throw new RuntimeException("Simulated task failure");
            }

            task.setProgressPercentage(progress);
            if (progress == 100) {
                task.setStatus(TaskStatus.COMPLETED);
                task.setCompletedAt(LocalDateTime.now());
            }
            taskRepository.save(task);
        }
    }

    private long getStepDuration(TaskType type) {
        switch (type) {
            case THUMBNAIL_EXTRACTION: return 400; // ~2 seconds total
            case PROXY_GENERATION: return 800;     // ~4 seconds total
            case AUDIO_TRANSCRIPTION: return 1000;  // ~5 seconds total
            default: return 500;
        }
    }
}
