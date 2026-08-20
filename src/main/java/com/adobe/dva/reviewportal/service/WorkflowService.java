package com.adobe.dva.reviewportal.service;

import com.adobe.dva.reviewportal.dto.response.WorkflowTaskResponse;
import java.util.List;

public interface WorkflowService {
    void executeIngestWorkflow(Long assetId, String originalFileKey);
    List<WorkflowTaskResponse> getWorkflowTasks(Long assetId);
}
