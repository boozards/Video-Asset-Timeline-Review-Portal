package com.adobe.dva.reviewportal.dto.request;

public record CreateCommentRequest(
        String author,
        String content,
        Double timestampInSeconds
) {}
