package com.adobe.dva.reviewportal.dto.response;

import com.adobe.dva.reviewportal.model.Comment;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        Long assetId,
        String author,
        String content,
        Double timestampInSeconds,
        LocalDateTime createdAt
) {
    public static CommentResponse from(Comment comment) {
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

    public static CommentResponse fromEntity(Comment comment) {
        return from(comment);
    }
}
