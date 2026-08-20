package com.adobe.dva.reviewportal.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;

@Entity
@Table(name = "workflow_tasks")
public class WorkflowTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_asset_id", nullable = false)
    @JsonIgnore // Prevent Jackson from trying to serialize lazy-loading Hibernate proxy
    private VideoAsset videoAsset;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    @Column(name = "progress_percentage", nullable = false)
    private int progressPercentage;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // Constructors
    public WorkflowTask() {}

    public WorkflowTask(Long id, VideoAsset videoAsset, TaskType type, TaskStatus status, int progressPercentage, String errorMessage, LocalDateTime startedAt, LocalDateTime completedAt) {
        this.id = id;
        this.videoAsset = videoAsset;
        this.type = type;
        this.status = status;
        this.progressPercentage = progressPercentage;
        this.errorMessage = errorMessage;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    // Static Builder Method
    public static WorkflowTaskBuilder builder() {
        return new WorkflowTaskBuilder();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public VideoAsset getVideoAsset() { return videoAsset; }
    public void setVideoAsset(VideoAsset videoAsset) { this.videoAsset = videoAsset; }

    public TaskType getType() { return type; }
    public void setType(TaskType type) { this.type = type; }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }

    public int getProgressPercentage() { return progressPercentage; }
    public void setProgressPercentage(int progressPercentage) { this.progressPercentage = progressPercentage; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    // Static Builder Class
    public static class WorkflowTaskBuilder {
        private Long id;
        private VideoAsset videoAsset;
        private TaskType type;
        private TaskStatus status;
        private int progressPercentage;
        private String errorMessage;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;

        public WorkflowTaskBuilder id(Long id) { this.id = id; return this; }
        public WorkflowTaskBuilder videoAsset(VideoAsset videoAsset) { this.videoAsset = videoAsset; return this; }
        public WorkflowTaskBuilder type(TaskType type) { this.type = type; return this; }
        public WorkflowTaskBuilder status(TaskStatus status) { this.status = status; return this; }
        public WorkflowTaskBuilder progressPercentage(int progressPercentage) { this.progressPercentage = progressPercentage; return this; }
        public WorkflowTaskBuilder errorMessage(String errorMessage) { this.errorMessage = errorMessage; return this; }
        public WorkflowTaskBuilder startedAt(LocalDateTime startedAt) { this.startedAt = startedAt; return this; }
        public WorkflowTaskBuilder completedAt(LocalDateTime completedAt) { this.completedAt = completedAt; return this; }

        public WorkflowTask build() {
            return new WorkflowTask(id, videoAsset, type, status, progressPercentage, errorMessage, startedAt, completedAt);
        }
    }
}
