package com.formflow.repository;

import com.formflow.entity.User;
import com.formflow.entity.WorkflowInstance;
import com.formflow.enums.WorkflowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, Long> {

    Optional<WorkflowInstance> findByInstanceNo(String instanceNo);

    List<WorkflowInstance> findBySubmitterOrderByCreatedAtDesc(User submitter);

    List<WorkflowInstance> findByStatus(WorkflowStatus status);

    List<WorkflowInstance> findBySubmitterAndStatus(User submitter, WorkflowStatus status);

    @Query("SELECT w FROM WorkflowInstance w WHERE w.definition.id = :definitionId ORDER BY w.createdAt DESC")
    List<WorkflowInstance> findByDefinitionId(@Param("definitionId") Long definitionId);

    @Query("SELECT w FROM WorkflowInstance w WHERE w.currentNodeId = :nodeId AND w.status = 'IN_PROGRESS'")
    List<WorkflowInstance> findByCurrentNodeIdAndInProgress(@Param("nodeId") Long nodeId);
}
