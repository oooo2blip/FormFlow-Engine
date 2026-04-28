package com.formflow.entity;

import com.formflow.enums.WorkflowStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "workflow_instances")
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkflowInstance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "definition_id", nullable = false)
    private WorkflowDefinition definition;

    @Column(name = "instance_no", unique = true, length = 50)
    private String instanceNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitter_id", nullable = false)
    private User submitter;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private WorkflowStatus status = WorkflowStatus.PENDING;

    @Column(name = "current_node_id")
    private Long currentNodeId;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @OneToMany(mappedBy = "workflowInstance", cascade = CascadeType.ALL)
    private List<WorkflowTask> tasks = new ArrayList<>();

    @OneToMany(mappedBy = "workflowInstance", cascade = CascadeType.ALL)
    private List<ApprovalHistory> approvalHistory = new ArrayList<>();

    @OneToOne(mappedBy = "workflowInstance")
    private FormInstance formInstance;
}
