package com.formflow.repository;

import com.formflow.entity.FormTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FormTemplateRepository extends JpaRepository<FormTemplate, Long> {

    Optional<FormTemplate> findByCode(String code);

    List<FormTemplate> findByIsEnabledTrueOrderByCreatedAtDesc();

    List<FormTemplate> findByIsEnabledTrueAndIsPublishedTrueOrderByCreatedAtDesc();

    List<FormTemplate> findByCategory(String category);

    @Query("SELECT f FROM FormTemplate f WHERE f.workflowDefinition.id = :workflowId")
    List<FormTemplate> findByWorkflowDefinitionId(@Param("workflowId") Long workflowId);

    Boolean existsByCode(String code);
}
