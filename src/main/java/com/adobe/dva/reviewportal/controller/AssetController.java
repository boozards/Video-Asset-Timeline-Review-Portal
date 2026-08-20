package com.adobe.dva.reviewportal.controller;

import com.adobe.dva.reviewportal.dto.request.CreateCommentRequest;
import com.adobe.dva.reviewportal.dto.response.AssetResponse;
import com.adobe.dva.reviewportal.dto.response.CommentResponse;
import com.adobe.dva.reviewportal.dto.response.WorkflowTaskResponse;
import com.adobe.dva.reviewportal.service.AssetService;
import com.adobe.dva.reviewportal.service.CommentService;
import com.adobe.dva.reviewportal.service.WorkflowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
@CrossOrigin(origins = "*")
public class AssetController {

    private static final Logger log = LoggerFactory.getLogger(AssetController.class);

    private final AssetService assetService;
    private final CommentService commentService;
    private final WorkflowService workflowService;

    public AssetController(AssetService assetService,
                           CommentService commentService,
                           WorkflowService workflowService) {
        this.assetService = assetService;
        this.commentService = commentService;
        this.workflowService = workflowService;
    }

    /**
     * 1. Get all video assets
     */
    @GetMapping
    public ResponseEntity<List<AssetResponse>> getAllAssets() {
        return ResponseEntity.ok(assetService.getAllAssets());
    }

    /**
     * 2. Get specific asset by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<AssetResponse> getAssetById(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.getAssetById(id));
    }

    /**
     * 3. Create a new video asset and initiate background workflows
     */
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<AssetResponse> createAsset(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String name,
            @RequestParam("description") String description) {
        AssetResponse response = assetService.createAsset(file, name, description);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 4. Get all review comments for an asset
     */
    @GetMapping("/{id}/comments")
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(commentService.getCommentsByAssetId(id));
    }

    /**
     * 5. Add a time-anchored comment to an asset
     */
    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long id,
            @RequestBody CreateCommentRequest request) {
        CommentResponse response = commentService.addComment(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 6. Get background workflow tasks for an asset
     */
    @GetMapping("/{id}/tasks")
    public ResponseEntity<List<WorkflowTaskResponse>> getWorkflowTasks(@PathVariable Long id) {
        return ResponseEntity.ok(workflowService.getWorkflowTasks(id));
    }

    /**
     * 7. Trigger a retry for a failed video asset pipeline
     */
    @PostMapping("/{id}/retry")
    public ResponseEntity<AssetResponse> retryWorkflow(@PathVariable Long id) {
        AssetResponse response = assetService.retryWorkflow(id);
        return ResponseEntity.ok(response);
    }
}
