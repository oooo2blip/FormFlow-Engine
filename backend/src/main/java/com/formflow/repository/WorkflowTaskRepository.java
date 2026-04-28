package com.formflow.repository;

import com.formflow.entity.User;
import com.formflow.entity.WorkflowInstance;
import com.formflow.entity.WorkflowTask;
import com.formflow.enums.WorkflowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowTaskRepository extends JpaRepository<WorkflowTask, Long> {

    Optional<WorkflowTask> findByTaskNo(String taskNo);

    List<WorkflowTask> findByAssigneeOrderByCreatedAtDesc(User assignee);

    Page<WorkflowTask> findByAssigneeOrderByCreatedAtDesc(User assignee, Pageable pageable);

    List<WorkflowTask> findByAssigneeAndStatusOrderByCreatedAtDesc(User assignee, WorkflowStatus status);

    Page<WorkflowTask> findByAssigneeAndStatusOrderByCreatedAtDesc(User assignee, WorkflowStatus status, Pageable pageable);

    List<WorkflowTask> findByWorkflowInstanceOrderByCreatedAt(WorkflowInstance instance);

    @Query("SELECT t FROM WorkflowTask t WHERE t.assignee.id = :assigneeId AND t.status IN :statuses ORDER BY t.createdAt DESC")
    List<WorkflowTask> findByAssigneeIdAndStatusIn(
        @Param("assigneeId") Long assigneeId,
        @Param("statuses") List<WorkflowStatus> statuses
    );

    @Query("SELECT t FROM WorkflowTask t WHERE t.workflowInstance.id = :instanceId AND t.status = 'PENDING'")
    List<WorkflowTask> findPendingTasksByInstanceId(@Param("instanceId") Long instanceId);

    @Query("SELECT t FROM WorkflowTask t WHERE t.nodeId = :nodeId AND t.status = 'PENDING'")
    List<WorkflowTask> findPendingTasksByNodeId(@Param("nodeId") Long nodeId);

    @Query("SELECT COUNT(t) FROM WorkflowTask t WHERE t.assignee.id = :assigneeId AND t.status = 'PENDING'")
    Long countPendingTasksByAssigneeId(@Param("assigneeId") Long assigneeId);
}
