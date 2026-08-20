package com.adobe.dva.reviewportal.dto.response;

import com.adobe.dva.reviewportal.model.AssetStatus;
import com.adobe.dva.reviewportal.model.VideoAsset;
import java.time.LocalDateTime;

public class AssetResponse {
    private Long id;
    private String name;
    private String description;
    private String videoUrl;
    private String thumbnailUrl;
    private Double durationInSeconds;
    private AssetStatus status;
    private LocalDateTime createdAt;

    public AssetResponse() {}

    public AssetResponse(Long id, String name, String description, String videoUrl, String thumbnailUrl, Double durationInSeconds, AssetStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.videoUrl = videoUrl;
        this.thumbnailUrl = thumbnailUrl;
        this.durationInSeconds = durationInSeconds;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static AssetResponse fromEntity(VideoAsset asset) {
        if (asset == null) return null;
        return new AssetResponse(
            asset.getId(),
            asset.getName(),
            asset.getDescription(),
            asset.getVideoUrl(),
            asset.getThumbnailUrl(),
            asset.getDurationInSeconds(),
            asset.getStatus(),
            asset.getCreatedAt()
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }

    public Double getDurationInSeconds() { return durationInSeconds; }
    public void setDurationInSeconds(Double durationInSeconds) { this.durationInSeconds = durationInSeconds; }

    public AssetStatus getStatus() { return status; }
    public void setStatus(AssetStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
