package com.formflow.repository;

import com.formflow.entity.WorkflowDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowDefinitionRepository extends JpaRepository<WorkflowDefinition, Long> {

    Optional<WorkflowDefinition> findByCode(String code);

    List<WorkflowDefinition> findByIsEnabledTrueOrderByCreatedAtDesc();

    Boolean existsByCode(String code);
}
