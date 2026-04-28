package com.formflow.service;

import com.formflow.entity.User;
import com.formflow.entity.WorkflowTask;
import com.formflow.enums.ApprovalAction;
import com.formflow.enums.WorkflowStatus;
import com.formflow.repository.WorkflowTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class WorkflowTaskService {

    @Autowired
    private WorkflowTaskRepository workflowTaskRepository;

    @Autowired
    private WorkflowService workflowService;

    public Optional<WorkflowTask> findById(Long id) {
        return workflowTaskRepository.findById(id);
    }

    public Optional<WorkflowTask> findByTaskNo(String taskNo) {
        return workflowTaskRepository.findByTaskNo(taskNo);
    }

    public List<WorkflowTask> findByAssignee(User assignee) {
        return workflowTaskRepository.findByAssigneeOrderByCreatedAtDesc(assignee);
    }

    public Page<WorkflowTask> findByAssignee(User assignee, Pageable pageable) {
        return workflowTaskRepository.findByAssigneeOrderByCreatedAtDesc(assignee, pageable);
    }

    public List<WorkflowTask> findPendingByAssignee(User assignee) {
        return workflowTaskRepository.findByAssigneeAndStatusOrderByCreatedAtDesc(assignee, WorkflowStatus.PENDING);
    }

    public Page<WorkflowTask> findPendingByAssignee(User assignee, Pageable pageable) {
        return workflowTaskRepository.findByAssigneeAndStatusOrderByCreatedAtDesc(assignee, WorkflowStatus.PENDING, pageable);
    }

    public List<WorkflowTask> findCompletedByAssignee(User assignee) {
        return workflowTaskRepository.findByAssigneeAndStatusOrderByCreatedAtDesc(assignee, WorkflowStatus.COMPLETED);
    }

    public Page<WorkflowTask> findCompletedByAssignee(User assignee, Pageable pageable) {
        return workflowTaskRepository.findByAssigneeAndStatusOrderByCreatedAtDesc(assignee, WorkflowStatus.COMPLETED, pageable);
    }

    public List<WorkflowTask> findPendingByAssigneeId(Long assigneeId) {
        return workflowTaskRepository.findByAssigneeIdAndStatusIn(
            assigneeId,
            Arrays.asList(WorkflowStatus.PENDING)
        );
    }

    public Long countPendingTasks(Long assigneeId) {
        return workflowTaskRepository.countPendingTasksByAssigneeId(assigneeId);
    }

    public WorkflowTask claimTask(Long taskId, User user) {
        WorkflowTask task = workflowTaskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("任务不存在"));
        
        if (task.getStatus() != WorkflowStatus.PENDING) {
            throw new RuntimeException("任务状态不允许认领");
        }
        
        if (task.getAssignee() != null && !task.getAssignee().getId().equals(user.getId())) {
            throw new RuntimeException("任务已被其他人认领");
        }
        
        task.setAssignee(user);
        task.setClaimTime(java.time.LocalDateTime.now());
        
        return workflowTaskRepository.save(task);
    }

    public WorkflowTask approve(Long taskId, User approver, String comment) {
        return workflowService.completeTask(taskId, approver, ApprovalAction.APPROVE, comment);
    }

    public WorkflowTask reject(Long taskId, User approver, String comment) {
        return workflowService.completeTask(taskId, approver, ApprovalAction.REJECT, comment);
    }

    public WorkflowTask transfer(Long taskId, User currentUser, User targetUser, String comment) {
        WorkflowTask task = workflowTaskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("任务不存在"));
        
        if (task.getStatus() != WorkflowStatus.PENDING) {
            throw new RuntimeException("任务状态不允许转办");
        }
        
        if (task.getAssignee() != null && !task.getAssignee().getId().equals(currentUser.getId())) {
            throw new RuntimeException("无权操作此任务");
        }
        
        task.setAssignee(targetUser);
        
        return workflowTaskRepository.save(task);
    }
}
