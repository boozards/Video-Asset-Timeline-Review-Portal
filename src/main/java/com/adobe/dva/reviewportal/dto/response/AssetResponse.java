package com.adobe.dva.reviewportal.dto.response;

import com.adobe.dva.reviewportal.model.AssetStatus;
import com.adobe.dva.reviewportal.model.VideoAsset;

import java.time.LocalDateTime;

public record AssetResponse(
        Long id,
        String name,
        String description,
        String videoUrl,
        String thumbnailUrl,
        Double durationInSeconds,
        AssetStatus status,
        LocalDateTime createdAt
) {
    public static AssetResponse from(VideoAsset asset) {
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

    public static AssetResponse fromEntity(VideoAsset asset) {
        return from(asset);
    }
}
