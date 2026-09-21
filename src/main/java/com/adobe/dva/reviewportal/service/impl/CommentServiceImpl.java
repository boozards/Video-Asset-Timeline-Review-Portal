package com.adobe.dva.reviewportal.service.impl;

import com.adobe.dva.reviewportal.dto.request.CreateCommentRequest;
import com.adobe.dva.reviewportal.dto.response.CommentResponse;
import com.adobe.dva.reviewportal.exception.ResourceNotFoundException;
import com.adobe.dva.reviewportal.model.Comment;
import com.adobe.dva.reviewportal.model.VideoAsset;
import com.adobe.dva.reviewportal.repository.CommentRepository;
import com.adobe.dva.reviewportal.repository.VideoAssetRepository;
import com.adobe.dva.reviewportal.service.CommentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final VideoAssetRepository assetRepository;

    public CommentServiceImpl(CommentRepository commentRepository, VideoAssetRepository assetRepository) {
        this.commentRepository = commentRepository;
        this.assetRepository = assetRepository;
    }

    @Override
    public List<CommentResponse> getCommentsByAssetId(Long assetId) {
        if (!assetRepository.existsById(assetId)) {
            throw new ResourceNotFoundException("Video asset not found with ID: " + assetId);
        }
        return commentRepository.findByVideoAssetIdOrderByTimestampInSecondsAsc(assetId)
                .stream()
                .map(CommentResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CommentResponse addComment(Long assetId, CreateCommentRequest request) {
        VideoAsset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Video asset not found with ID: " + assetId));

        Double timestamp = request.timestampInSeconds();
        if (timestamp == null || timestamp < 0) {
            timestamp = 0.0;
        }
        if (asset.getDurationInSeconds() != null && timestamp > asset.getDurationInSeconds()) {
            timestamp = asset.getDurationInSeconds();
        }

        String author = request.author();
        if (author == null || author.isBlank()) {
            author = "Reviewer";
        }

        Comment comment = Comment.builder()
                .videoAsset(asset)
                .author(author.trim())
                .content(request.content() != null ? request.content().trim() : "")
                .timestampInSeconds(timestamp)
                .createdAt(LocalDateTime.now())
                .build();

        Comment saved = commentRepository.save(comment);
        return CommentResponse.from(saved);
    }
}
