package com.adobe.dva.reviewportal.dto.request;

import java.time.LocalDateTime;

public class CreateCommentRequest {
    private String author;
    private String content;
    private Double timestampInSeconds;

    public CreateCommentRequest() {}

    public CreateCommentRequest(String author, String content, Double timestampInSeconds) {
        this.author = author;
        this.content = content;
        this.timestampInSeconds = timestampInSeconds;
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Double getTimestampInSeconds() { return timestampInSeconds; }
    public void setTimestampInSeconds(Double timestampInSeconds) { this.timestampInSeconds = timestampInSeconds; }
}
