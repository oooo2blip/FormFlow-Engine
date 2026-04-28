package com.formflow.entity;

import com.formflow.enums.ApprovalAction;
import com.formflow.enums.WorkflowStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Entity
@Table(name = "workflow_tasks")
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkflowTask extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_instance_id", nullable = false)
    private WorkflowInstance workflowInstance;

    @Column(name = "task_no", unique = true, length = 50)
    private String taskNo;

    @Column(name = "node_id")
    private Long nodeId;

    @Column(name = "node_name", length = 100)
    private String nodeName;

    @Column(name = "node_type", length = 20)
    private String nodeType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitter_id", nullable = false)
    private User submitter;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private WorkflowStatus status = WorkflowStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "action")
    private ApprovalAction action;

    @Column(name = "comment", length = 500)
    private String comment;

    @Column(name = "claim_time")
    private LocalDateTime claimTime;

    @Column(name = "complete_time")
    private LocalDateTime completeTime;

    @Column(name = "due_time")
    private LocalDateTime dueTime;

    @Column(name = "priority")
    private Integer priority = 0;
}
