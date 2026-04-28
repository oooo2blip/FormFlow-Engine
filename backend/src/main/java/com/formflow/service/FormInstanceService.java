package com.formflow.service;

import com.formflow.entity.FormInstance;
import com.formflow.entity.FormTemplate;
import com.formflow.entity.User;
import com.formflow.entity.WorkflowInstance;
import com.formflow.enums.WorkflowStatus;
import com.formflow.repository.FormInstanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class FormInstanceService {

    @Autowired
    private FormInstanceRepository formInstanceRepository;

    @Autowired
    private FormTemplateService formTemplateService;

    @Autowired
    private WorkflowService workflowService;

    public FormInstance createDraft(FormTemplate template, User submitter, Map<String, Object> formData) {
        FormInstance instance = new FormInstance();
        instance.setInstanceNo(generateInstanceNo());
        instance.setTemplate(template);
        instance.setSubmitter(submitter);
        instance.setFormData(formData);
        instance.setStatus(WorkflowStatus.DRAFT);
        instance.setTitle(generateTitle(template, formData));
        return formInstanceRepository.save(instance);
    }

    public FormInstance submit(FormTemplate template, User submitter, Map<String, Object> formData) {
        FormInstance instance = createDraft(template, submitter, formData);
        instance.setStatus(WorkflowStatus.PENDING);
        instance.setSubmittedAt(LocalDateTime.now());
        
        if (template.getWorkflowDefinition() != null) {
            WorkflowInstance workflowInstance = workflowService.startProcess(
                template.getWorkflowDefinition(),
                submitter,
                formData
            );
            instance.setWorkflowInstance(workflowInstance);
            instance.setStatus(WorkflowStatus.IN_PROGRESS);
            instance.setCurrentNodeId(workflowInstance.getCurrentNodeId());
        } else {
            instance.setStatus(WorkflowStatus.COMPLETED);
            instance.setCompletedAt(LocalDateTime.now());
        }
        
        return formInstanceRepository.save(instance);
    }

    public FormInstance submitDraft(Long id, Map<String, Object> formData) {
        FormInstance instance = formInstanceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("表单实例不存在"));
        
        if (instance.getStatus() != WorkflowStatus.DRAFT) {
            throw new RuntimeException("只能提交草稿状态的表单");
        }
        
        instance.setFormData(formData);
        instance.setStatus(WorkflowStatus.PENDING);
        instance.setSubmittedAt(LocalDateTime.now());
        instance.setTitle(generateTitle(instance.getTemplate(), formData));
        
        if (instance.getTemplate().getWorkflowDefinition() != null) {
            WorkflowInstance workflowInstance = workflowService.startProcess(
                instance.getTemplate().getWorkflowDefinition(),
                instance.getSubmitter(),
                formData
            );
            instance.setWorkflowInstance(workflowInstance);
            instance.setStatus(WorkflowStatus.IN_PROGRESS);
            instance.setCurrentNodeId(workflowInstance.getCurrentNodeId());
        } else {
            instance.setStatus(WorkflowStatus.COMPLETED);
            instance.setCompletedAt(LocalDateTime.now());
        }
        
        return formInstanceRepository.save(instance);
    }

    public FormInstance updateDraft(Long id, Map<String, Object> formData) {
        FormInstance instance = formInstanceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("表单实例不存在"));
        
        if (instance.getStatus() != WorkflowStatus.DRAFT) {
            throw new RuntimeException("只能修改草稿状态的表单");
        }
        
        instance.setFormData(formData);
        instance.setTitle(generateTitle(instance.getTemplate(), formData));
        return formInstanceRepository.save(instance);
    }

    public Optional<FormInstance> findById(Long id) {
        return formInstanceRepository.findById(id);
    }

    public Optional<FormInstance> findByInstanceNo(String instanceNo) {
        return formInstanceRepository.findByInstanceNo(instanceNo);
    }

    public List<FormInstance> findBySubmitter(User submitter) {
        return formInstanceRepository.findBySubmitterOrderByCreatedAtDesc(submitter);
    }

    public Page<FormInstance> findBySubmitter(User submitter, Pageable pageable) {
        return formInstanceRepository.findBySubmitterOrderByCreatedAtDesc(submitter, pageable);
    }

    public List<FormInstance> findByStatus(WorkflowStatus status) {
        return formInstanceRepository.findByStatus(status);
    }

    public Page<FormInstance> findByStatus(WorkflowStatus status, Pageable pageable) {
        return formInstanceRepository.findByStatus(status, pageable);
    }

    public List<FormInstance> findBySubmitterAndStatus(User submitter, WorkflowStatus status) {
        return formInstanceRepository.findBySubmitterAndStatus(submitter, status);
    }

    public Page<FormInstance> findBySubmitterAndStatus(User submitter, WorkflowStatus status, Pageable pageable) {
        return formInstanceRepository.findBySubmitterAndStatus(submitter, status, pageable);
    }

    public List<FormInstance> findByTemplateId(Long templateId) {
        return formInstanceRepository.findByTemplateId(templateId);
    }

    public List<FormInstance> findByDepartmentId(Long departmentId) {
        return formInstanceRepository.findByDepartmentId(departmentId);
    }

    public void cancel(Long id) {
        FormInstance instance = formInstanceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("表单实例不存在"));
        
        if (instance.getStatus() == WorkflowStatus.COMPLETED || 
            instance.getStatus() == WorkflowStatus.CANCELLED ||
            instance.getStatus() == WorkflowStatus.REJECTED) {
            throw new RuntimeException("当前状态无法取消");
        }
        
        instance.setStatus(WorkflowStatus.CANCELLED);
        
        if (instance.getWorkflowInstance() != null) {
            workflowService.cancelProcess(instance.getWorkflowInstance().getId());
        }
        
        formInstanceRepository.save(instance);
    }

    public void delete(Long id) {
        FormInstance instance = formInstanceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("表单实例不存在"));
        
        if (instance.getStatus() == WorkflowStatus.IN_PROGRESS || 
            instance.getStatus() == WorkflowStatus.PENDING) {
            throw new RuntimeException("进行中的表单无法删除，请先取消或等待审批完成");
        }
        
        instance.setIsDeleted(true);
        formInstanceRepository.save(instance);
    }

    private String generateInstanceNo() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomPart = String.format("%06d", (int) (Math.random() * 1000000));
        return "FF" + datePart + randomPart;
    }

    private String generateTitle(FormTemplate template, Map<String, Object> formData) {
        return template.getName() + " - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
}
