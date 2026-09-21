package com.adobe.dva.reviewportal.dto.response;

import com.adobe.dva.reviewportal.model.TaskStatus;
import com.adobe.dva.reviewportal.model.TaskType;
import com.adobe.dva.reviewportal.model.WorkflowTask;

import java.time.LocalDateTime;

public record WorkflowTaskResponse(
        Long id,
        Long assetId,
        TaskType type,
        TaskStatus status,
        int progressPercentage,
        String errorMessage,
        LocalDateTime startedAt,
        LocalDateTime completedAt
) {
    public static WorkflowTaskResponse from(WorkflowTask task) {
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

    public static WorkflowTaskResponse fromEntity(WorkflowTask task) {
        return from(task);
    }
}
