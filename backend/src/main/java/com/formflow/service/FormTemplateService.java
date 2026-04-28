package com.formflow.service;

import com.formflow.entity.FormTemplate;
import com.formflow.repository.FormTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FormTemplateService {

    @Autowired
    private FormTemplateRepository formTemplateRepository;

    public FormTemplate create(FormTemplate template) {
        if (template.getCode() != null && formTemplateRepository.existsByCode(template.getCode())) {
            throw new RuntimeException("表单编码已存在");
        }
        template.setVersion(1);
        template.setIsEnabled(true);
        template.setIsPublished(false);
        return formTemplateRepository.save(template);
    }

    public FormTemplate update(Long id, FormTemplate template) {
        FormTemplate existing = formTemplateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("表单模板不存在"));
        
        existing.setName(template.getName());
        existing.setDescription(template.getDescription());
        existing.setCategory(template.getCategory());
        existing.setSchema(template.getSchema());
        existing.setFields(template.getFields());
        existing.setWorkflowDefinition(template.getWorkflowDefinition());
        existing.setVersion(existing.getVersion() + 1);
        
        return formTemplateRepository.save(existing);
    }

    public void delete(Long id) {
        FormTemplate template = formTemplateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("表单模板不存在"));
        template.setIsDeleted(true);
        formTemplateRepository.save(template);
    }

    public Optional<FormTemplate> findById(Long id) {
        return formTemplateRepository.findById(id);
    }

    public Optional<FormTemplate> findByCode(String code) {
        return formTemplateRepository.findByCode(code);
    }

    public List<FormTemplate> findAll() {
        return formTemplateRepository.findAll();
    }

    public List<FormTemplate> findAllEnabled() {
        return formTemplateRepository.findByIsEnabledTrueOrderByCreatedAtDesc();
    }

    public List<FormTemplate> findAllPublished() {
        return formTemplateRepository.findByIsEnabledTrueAndIsPublishedTrueOrderByCreatedAtDesc();
    }

    public FormTemplate publish(Long id) {
        FormTemplate template = formTemplateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("表单模板不存在"));
        template.setIsPublished(true);
        return formTemplateRepository.save(template);
    }

    public FormTemplate unpublish(Long id) {
        FormTemplate template = formTemplateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("表单模板不存在"));
        template.setIsPublished(false);
        return formTemplateRepository.save(template);
    }

    public FormTemplate enable(Long id) {
        FormTemplate template = formTemplateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("表单模板不存在"));
        template.setIsEnabled(true);
        return formTemplateRepository.save(template);
    }

    public FormTemplate disable(Long id) {
        FormTemplate template = formTemplateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("表单模板不存在"));
        template.setIsEnabled(false);
        return formTemplateRepository.save(template);
    }
}
