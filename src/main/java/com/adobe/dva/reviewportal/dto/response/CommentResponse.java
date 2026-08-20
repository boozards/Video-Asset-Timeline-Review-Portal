package com.adobe.dva.reviewportal.dto.response;

import com.adobe.dva.reviewportal.model.Comment;
import java.time.LocalDateTime;

public class CommentResponse {
    private Long id;
    private Long assetId;
    private String author;
    private String content;
    private Double timestampInSeconds;
    private LocalDateTime createdAt;

    public CommentResponse() {}

    public CommentResponse(Long id, Long assetId, String author, String content, Double timestampInSeconds, LocalDateTime createdAt) {
        this.id = id;
        this.assetId = assetId;
        this.author = author;
        this.content = content;
        this.timestampInSeconds = timestampInSeconds;
        this.createdAt = createdAt;
    }

    public static CommentResponse fromEntity(Comment comment) {
        if (comment == null) return null;
        Long assetId = comment.getVideoAsset() != null ? comment.getVideoAsset().getId() : null;
        return new CommentResponse(
            comment.getId(),
            assetId,
            comment.getAuthor(),
            comment.getContent(),
            comment.getTimestampInSeconds(),
            comment.getCreatedAt()
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAssetId() { return assetId; }
    public void setAssetId(Long assetId) { this.assetId = assetId; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Double getTimestampInSeconds() { return timestampInSeconds; }
    public void setTimestampInSeconds(Double timestampInSeconds) { this.timestampInSeconds = timestampInSeconds; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
