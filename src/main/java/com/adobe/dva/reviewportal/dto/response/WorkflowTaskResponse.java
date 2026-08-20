package com.adobe.dva.reviewportal.dto.response;

import com.adobe.dva.reviewportal.model.TaskStatus;
import com.adobe.dva.reviewportal.model.TaskType;
import com.adobe.dva.reviewportal.model.WorkflowTask;
import java.time.LocalDateTime;

public class WorkflowTaskResponse {
    private Long id;
    private Long assetId;
    private TaskType type;
    private TaskStatus status;
    private int progressPercentage;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    public WorkflowTaskResponse() {}

    public WorkflowTaskResponse(Long id, Long assetId, TaskType type, TaskStatus status, int progressPercentage, String errorMessage, LocalDateTime startedAt, LocalDateTime completedAt) {
        this.id = id;
        this.assetId = assetId;
        this.type = type;
        this.status = status;
        this.progressPercentage = progressPercentage;
        this.errorMessage = errorMessage;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    public static WorkflowTaskResponse fromEntity(WorkflowTask task) {
        if (task == null) return null;
        Long assetId = task.getVideoAsset() != null ? task.getVideoAsset().getId() : null;
        return new WorkflowTaskResponse(
            task.getId(),
            assetId,
            task.getType(),
            task.getStatus(),
            task.getProgressPercentage(),
            task.getErrorMessage(),
            task.getStartedAt(),
            task.getCompletedAt()
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAssetId() { return assetId; }
    public void setAssetId(Long assetId) { this.assetId = assetId; }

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
}
