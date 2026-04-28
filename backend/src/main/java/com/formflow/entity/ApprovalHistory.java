package com.formflow.entity;

import com.formflow.enums.ApprovalAction;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Entity
@Table(name = "approval_history")
@Data
@EqualsAndHashCode(callSuper = true)
public class ApprovalHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_instance_id", nullable = false)
    private WorkflowInstance workflowInstance;

    @Column(name = "node_id")
    private Long nodeId;

    @Column(name = "node_name", length = 100)
    private String nodeName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id")
    private User approver;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 20)
    private ApprovalAction action;

    @Column(name = "comment", length = 500)
    private String comment;

    @Column(name = "action_time")
    private LocalDateTime actionTime;

    @Column(name = "sequence")
    private Integer sequence;
}
