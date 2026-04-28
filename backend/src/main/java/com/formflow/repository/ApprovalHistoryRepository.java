package com.formflow.repository;

import com.formflow.entity.ApprovalHistory;
import com.formflow.entity.WorkflowInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, Long> {

    List<ApprovalHistory> findByWorkflowInstanceOrderBySequence(WorkflowInstance instance);

    @Query("SELECT a FROM ApprovalHistory a WHERE a.workflowInstance.id = :instanceId ORDER BY a.sequence ASC")
    List<ApprovalHistory> findByInstanceIdOrderBySequence(@Param("instanceId") Long instanceId);

    @Query("SELECT a FROM ApprovalHistory a WHERE a.approver.id = :approverId ORDER BY a.actionTime DESC")
    List<ApprovalHistory> findByApproverIdOrderByActionTimeDesc(@Param("approverId") Long approverId);

    @Query("SELECT MAX(a.sequence) FROM ApprovalHistory a WHERE a.workflowInstance.id = :instanceId")
    Integer findMaxSequenceByInstanceId(@Param("instanceId") Long instanceId);
}
