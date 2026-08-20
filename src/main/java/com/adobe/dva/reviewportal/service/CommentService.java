package com.adobe.dva.reviewportal.service;

import com.adobe.dva.reviewportal.dto.request.CreateCommentRequest;
import com.adobe.dva.reviewportal.dto.response.CommentResponse;
import java.util.List;

public interface CommentService {
    List<CommentResponse> getCommentsByAssetId(Long assetId);
    CommentResponse addComment(Long assetId, CreateCommentRequest request);
}
