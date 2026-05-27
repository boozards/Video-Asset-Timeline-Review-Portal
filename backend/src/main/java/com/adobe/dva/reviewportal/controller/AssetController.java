package com.adobe.dva.reviewportal.controller;

import com.adobe.dva.reviewportal.model.*;
import com.adobe.dva.reviewportal.repository.CommentRepository;
import com.adobe.dva.reviewportal.repository.VideoAssetRepository;
import com.adobe.dva.reviewportal.repository.WorkflowTaskRepository;
import com.adobe.dva.reviewportal.service.WorkflowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/assets")
@CrossOrigin(origins = "*") // Allows connection from React client
public class AssetController {

    private static final Logger log = LoggerFactory.getLogger(AssetController.class);

    private final VideoAssetRepository assetRepository;
    private final CommentRepository commentRepository;
    private final WorkflowTaskRepository taskRepository;
    private final WorkflowService workflowService;

    // Standard constructor for dependency injection
    public AssetController(VideoAssetRepository assetRepository, 
                           CommentRepository commentRepository, 
                           WorkflowTaskRepository taskRepository, 
                           WorkflowService workflowService) {
        this.assetRepository = assetRepository;
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.workflowService = workflowService;
    }

    // 1. Get all video assets
    @GetMapping
    public ResponseEntity<List<VideoAsset>> getAllAssets() {
        return ResponseEntity.ok(assetRepository.findAll());
    }

    // 2. Get specific asset details
    @GetMapping("/{id}")
    public ResponseEntity<VideoAsset> getAssetById(@PathVariable Long id) {
        return assetRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 3. Create a new video asset and trigger background workflows
    @PostMapping
    public ResponseEntity<VideoAsset> createAsset(@RequestBody VideoAsset asset) {
        log.info("Registering new video asset: {}", asset.getName());
        asset.setStatus(AssetStatus.PENDING);
        asset.setCreatedAt(LocalDateTime.now());
        
        // Seed default thumbnail if not specified
        if (asset.getThumbnailUrl() == null || asset.getThumbnailUrl().isEmpty()) {
            asset.setThumbnailUrl("https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=400&q=80"); // default abstract gradient
        }

        VideoAsset savedAsset = assetRepository.save(asset);

        // Trigger asynchronous cloud video ingest pipeline
        workflowService.executeIngestWorkflow(savedAsset.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(savedAsset);
    }

    // 4. Get all comments for a video asset
    @GetMapping("/{id}/comments")
    public ResponseEntity<List<Comment>> getComments(@PathVariable Long id) {
        if (!assetRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        List<Comment> comments = commentRepository.findByVideoAssetIdOrderByTimestampInSecondsAsc(id);
        return ResponseEntity.ok(comments);
    }

    // 5. Add a new comment anchored to a timestamp
    @PostMapping("/{id}/comments")
    public ResponseEntity<Comment> addComment(@PathVariable Long id, @RequestBody Comment comment) {
        return assetRepository.findById(id).map(asset -> {
            // Validation: Ensure comment timestamp is positive and does not exceed video duration
            if (comment.getTimestampInSeconds() < 0) {
                comment.setTimestampInSeconds(0.0);
            }
            if (asset.getDurationInSeconds() != null && comment.getTimestampInSeconds() > asset.getDurationInSeconds()) {
                comment.setTimestampInSeconds(asset.getDurationInSeconds());
            }

            comment.setVideoAsset(asset);
            comment.setCreatedAt(LocalDateTime.now());
            Comment savedComment = commentRepository.save(comment);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedComment);
        }).orElse(ResponseEntity.notFound().build());
    }

    // 6. Get all workflow task states for a video asset
    @GetMapping("/{id}/tasks")
    public ResponseEntity<List<WorkflowTask>> getWorkflowTasks(@PathVariable Long id) {
        if (!assetRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(taskRepository.findByVideoAssetId(id));
    }

    // 7. Trigger a retry for a failed video asset workflow
    @PostMapping("/{id}/retry")
    public ResponseEntity<VideoAsset> retryWorkflow(@PathVariable Long id) {
        return assetRepository.findById(id).map(asset -> {
            if (asset.getStatus() != AssetStatus.FAILED) {
                return ResponseEntity.badRequest().<VideoAsset>body(null);
            }

            log.info("Retrying failed cloud ingest pipeline for asset ID: {}", id);

            // Recovery Mechanism: If the original description had 'fail', strip it so retry succeeds!
            if (asset.getDescription() != null && asset.getDescription().toLowerCase().contains("fail")) {
                String fixedDesc = asset.getDescription()
                        .replaceAll("(?i)fail", "recovered");
                asset.setDescription(fixedDesc);
            }

            // Reset asset status
            asset.setStatus(AssetStatus.PENDING);
            assetRepository.save(asset);

            // Clean up previous task logs to start fresh
            List<WorkflowTask> oldTasks = taskRepository.findByVideoAssetId(id);
            taskRepository.deleteAll(oldTasks);

            // Re-trigger the async transcode pipeline
            workflowService.executeIngestWorkflow(asset.getId());

            return ResponseEntity.ok(asset);
        }).orElse(ResponseEntity.notFound().build());
    }
}
