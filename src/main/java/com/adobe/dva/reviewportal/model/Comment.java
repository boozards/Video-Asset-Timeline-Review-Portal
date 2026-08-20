package com.adobe.dva.reviewportal.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_asset_id", nullable = false)
    @JsonIgnore // Prevent Jackson from trying to serialize lazy-loading Hibernate proxy
    private VideoAsset videoAsset;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(name = "timestamp_in_seconds", nullable = false)
    private Double timestampInSeconds;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Constructors
    public Comment() {}

    public Comment(Long id, VideoAsset videoAsset, String author, String content, Double timestampInSeconds, LocalDateTime createdAt) {
        this.id = id;
        this.videoAsset = videoAsset;
        this.author = author;
        this.content = content;
        this.timestampInSeconds = timestampInSeconds;
        this.createdAt = createdAt;
    }

    // Static Builder Method
    public static CommentBuilder builder() {
        return new CommentBuilder();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public VideoAsset getVideoAsset() { return videoAsset; }
    public void setVideoAsset(VideoAsset videoAsset) { this.videoAsset = videoAsset; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Double getTimestampInSeconds() { return timestampInSeconds; }
    public void setTimestampInSeconds(Double timestampInSeconds) { this.timestampInSeconds = timestampInSeconds; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Static Builder Class
    public static class CommentBuilder {
        private Long id;
        private VideoAsset videoAsset;
        private String author;
        private String content;
        private Double timestampInSeconds;
        private LocalDateTime createdAt;

        public CommentBuilder id(Long id) { this.id = id; return this; }
        public CommentBuilder videoAsset(VideoAsset videoAsset) { this.videoAsset = videoAsset; return this; }
        public CommentBuilder author(String author) { this.author = author; return this; }
        public CommentBuilder content(String content) { this.content = content; return this; }
        public CommentBuilder timestampInSeconds(Double timestampInSeconds) { this.timestampInSeconds = timestampInSeconds; return this; }
        public CommentBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public Comment build() {
            return new Comment(id, videoAsset, author, content, timestampInSeconds, createdAt);
        }
    }
}
