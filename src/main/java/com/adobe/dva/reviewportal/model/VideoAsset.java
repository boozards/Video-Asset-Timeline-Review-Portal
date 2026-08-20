package com.adobe.dva.reviewportal.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "video_assets")
public class VideoAsset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(name = "video_url", nullable = false)
    private String videoUrl;

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    @Column(name = "duration_in_seconds")
    private Double durationInSeconds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssetStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Constructors
    public VideoAsset() {}

    public VideoAsset(Long id, String name, String description, String videoUrl, String thumbnailUrl, Double durationInSeconds, AssetStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.videoUrl = videoUrl;
        this.thumbnailUrl = thumbnailUrl;
        this.durationInSeconds = durationInSeconds;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Static Builder Method
    public static VideoAssetBuilder builder() {
        return new VideoAssetBuilder();
    }

    // Getters and Setters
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

    // Static Builder Class
    public static class VideoAssetBuilder {
        private Long id;
        private String name;
        private String description;
        private String videoUrl;
        private String thumbnailUrl;
        private Double durationInSeconds;
        private AssetStatus status;
        private LocalDateTime createdAt;

        public VideoAssetBuilder id(Long id) { this.id = id; return this; }
        public VideoAssetBuilder name(String name) { this.name = name; return this; }
        public VideoAssetBuilder description(String description) { this.description = description; return this; }
        public VideoAssetBuilder videoUrl(String videoUrl) { this.videoUrl = videoUrl; return this; }
        public VideoAssetBuilder thumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; return this; }
        public VideoAssetBuilder durationInSeconds(Double durationInSeconds) { this.durationInSeconds = durationInSeconds; return this; }
        public VideoAssetBuilder status(AssetStatus status) { this.status = status; return this; }
        public VideoAssetBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public VideoAsset build() {
            return new VideoAsset(id, name, description, videoUrl, thumbnailUrl, durationInSeconds, status, createdAt);
        }
    }
}
