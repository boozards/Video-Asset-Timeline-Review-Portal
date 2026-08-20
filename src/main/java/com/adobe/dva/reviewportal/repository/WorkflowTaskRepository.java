package com.adobe.dva.reviewportal.repository;

import com.adobe.dva.reviewportal.model.WorkflowTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WorkflowTaskRepository extends JpaRepository<WorkflowTask, Long> {
    List<WorkflowTask> findByVideoAssetId(Long videoAssetId);
}
