package com.formflow.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "workflow_definitions")
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkflowDefinition extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "code", unique = true, length = 50)
    private String code;

    @Column(name = "description", length = 500)
    private String description;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "nodes", columnDefinition = "json")
    private List<Map<String, Object>> nodes = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "edges", columnDefinition = "json")
    private List<Map<String, Object>> edges = new ArrayList<>();

    @Column(name = "start_node_id")
    private Long startNodeId;

    @Column(name = "end_node_id")
    private Long endNodeId;

    @Column(name = "version")
    private Integer version = 1;

    @Column(name = "is_enabled")
    private Boolean isEnabled = true;

    @OneToMany(mappedBy = "workflowDefinition")
    private List<FormTemplate> formTemplates = new ArrayList<>();
}
