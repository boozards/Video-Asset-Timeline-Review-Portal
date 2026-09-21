package com.adobe.dva.reviewportal.service.impl;

import com.adobe.dva.reviewportal.dto.response.AssetResponse;
import com.adobe.dva.reviewportal.exception.ResourceNotFoundException;
import com.adobe.dva.reviewportal.exception.WorkflowException;
import com.adobe.dva.reviewportal.model.AssetStatus;
import com.adobe.dva.reviewportal.model.VideoAsset;
import com.adobe.dva.reviewportal.model.WorkflowTask;
import com.adobe.dva.reviewportal.repository.VideoAssetRepository;
import com.adobe.dva.reviewportal.repository.WorkflowTaskRepository;
import com.adobe.dva.reviewportal.service.AssetService;
import com.adobe.dva.reviewportal.service.StorageService;
import com.adobe.dva.reviewportal.service.WorkflowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AssetServiceImpl implements AssetService {

    private static final Logger log = LoggerFactory.getLogger(AssetServiceImpl.class);

    private final VideoAssetRepository assetRepository;
    private final WorkflowTaskRepository taskRepository;
    private final StorageService storageService;
    private final WorkflowService workflowService;

    public AssetServiceImpl(VideoAssetRepository assetRepository,
                            WorkflowTaskRepository taskRepository,
                            StorageService storageService,
                            WorkflowService workflowService) {
        this.assetRepository = assetRepository;
        this.taskRepository = taskRepository;
        this.storageService = storageService;
        this.workflowService = workflowService;
    }

    @Override
    public List<AssetResponse> getAllAssets() {
        return assetRepository.findAll()
                .stream()
                .map(AssetResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public AssetResponse getAssetById(Long id) {
        return assetRepository.findById(id)
                .map(AssetResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Video asset not found with ID: " + id));
    }

    @Override
    @Transactional
    public AssetResponse createAsset(MultipartFile file, String name, String description) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Video file must not be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Asset name must not be blank.");
        }

        log.info("Creating asset: {}", name);

        String extension = "";
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileKey = UUID.randomUUID() + extension;
        String publicUrl = storageService.uploadFile(file, fileKey);

        VideoAsset asset = VideoAsset.builder()
                .name(name.trim())
                .description(description != null ? description.trim() : "")
                .videoUrl(publicUrl)
                .status(AssetStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .thumbnailUrl("https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=400&q=80")
                .build();

        VideoAsset saved = assetRepository.save(asset);
        workflowService.executeIngestWorkflow(saved.getId(), fileKey);

        return AssetResponse.from(saved);
    }

    @Override
    @Transactional
    public AssetResponse retryWorkflow(Long id) {
        VideoAsset asset = assetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video asset not found with ID: " + id));

        if (asset.getStatus() != AssetStatus.FAILED) {
            throw new WorkflowException("Only failed assets can be retried.");
        }

        log.info("Retrying workflow for asset id={}", id);

        if (asset.getDescription() != null && asset.getDescription().toLowerCase().contains("fail")) {
            asset.setDescription(asset.getDescription().replaceAll("(?i)fail", "recovered"));
        }

        asset.setStatus(AssetStatus.PENDING);
        assetRepository.save(asset);

        List<WorkflowTask> oldTasks = taskRepository.findByVideoAssetId(id);
        taskRepository.deleteAll(oldTasks);

        workflowService.executeIngestWorkflow(asset.getId(), "retry.mp4");

        return AssetResponse.from(asset);
    }
}
