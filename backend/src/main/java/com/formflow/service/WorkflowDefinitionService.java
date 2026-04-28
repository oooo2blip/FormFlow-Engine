package com.formflow.service;

import com.formflow.entity.WorkflowDefinition;
import com.formflow.repository.WorkflowDefinitionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class WorkflowDefinitionService {

    @Autowired
    private WorkflowDefinitionRepository workflowDefinitionRepository;

    public WorkflowDefinition create(WorkflowDefinition definition) {
        if (definition.getCode() != null && workflowDefinitionRepository.existsByCode(definition.getCode())) {
            throw new RuntimeException("流程编码已存在");
        }
        definition.setVersion(1);
        definition.setIsEnabled(true);
        return workflowDefinitionRepository.save(definition);
    }

    public WorkflowDefinition update(Long id, WorkflowDefinition definition) {
        WorkflowDefinition existing = workflowDefinitionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("流程定义不存在"));
        
        existing.setName(definition.getName());
        existing.setDescription(definition.getDescription());
        existing.setNodes(definition.getNodes());
        existing.setEdges(definition.getEdges());
        existing.setStartNodeId(definition.getStartNodeId());
        existing.setEndNodeId(definition.getEndNodeId());
        existing.setVersion(existing.getVersion() + 1);
        
        return workflowDefinitionRepository.save(existing);
    }

    public void delete(Long id) {
        WorkflowDefinition definition = workflowDefinitionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("流程定义不存在"));
        definition.setIsDeleted(true);
        workflowDefinitionRepository.save(definition);
    }

    public Optional<WorkflowDefinition> findById(Long id) {
        return workflowDefinitionRepository.findById(id);
    }

    public Optional<WorkflowDefinition> findByCode(String code) {
        return workflowDefinitionRepository.findByCode(code);
    }

    public List<WorkflowDefinition> findAll() {
        return workflowDefinitionRepository.findAll();
    }

    public List<WorkflowDefinition> findAllEnabled() {
        return workflowDefinitionRepository.findByIsEnabledTrueOrderByCreatedAtDesc();
    }

    public WorkflowDefinition enable(Long id) {
        WorkflowDefinition definition = workflowDefinitionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("流程定义不存在"));
        definition.setIsEnabled(true);
        return workflowDefinitionRepository.save(definition);
    }

    public WorkflowDefinition disable(Long id) {
        WorkflowDefinition definition = workflowDefinitionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("流程定义不存在"));
        definition.setIsEnabled(false);
        return workflowDefinitionRepository.save(definition);
    }
}
