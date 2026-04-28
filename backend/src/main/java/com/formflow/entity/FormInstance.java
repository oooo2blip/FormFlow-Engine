package com.formflow.entity;

import com.formflow.enums.WorkflowStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "form_instances")
@Data
@EqualsAndHashCode(callSuper = true)
public class FormInstance extends BaseEntity {

    @Column(name = "instance_no", unique = true, length = 50)
    private String instanceNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    private FormTemplate template;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitter_id", nullable = false)
    private User submitter;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "form_data", columnDefinition = "json")
    private Map<String, Object> formData;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private WorkflowStatus status = WorkflowStatus.DRAFT;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "current_node_id")
    private Long currentNodeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_instance_id")
    private WorkflowInstance workflowInstance;

    @Column(name = "title", length = 200)
    private String title;
}
