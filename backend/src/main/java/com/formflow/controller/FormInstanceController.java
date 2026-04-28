package com.formflow.controller;

import com.formflow.dto.ApiResponse;
import com.formflow.entity.FormInstance;
import com.formflow.entity.FormTemplate;
import com.formflow.entity.User;
import com.formflow.enums.WorkflowStatus;
import com.formflow.repository.FormTemplateRepository;
import com.formflow.repository.UserRepository;
import com.formflow.service.FormInstanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/form-instances")
public class FormInstanceController {

    @Autowired
    private FormInstanceService formInstanceService;

    @Autowired
    private FormTemplateRepository formTemplateRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<FormInstance>>> getMyForms(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        List<FormInstance> instances = formInstanceService.findBySubmitter(user);
        return ResponseEntity.ok(ApiResponse.success(instances));
    }

    @GetMapping("/my/page")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMyFormsPage(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        User user = userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<FormInstance> instancePage = formInstanceService.findBySubmitter(user, pageable);
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", instancePage.getContent());
        result.put("totalElements", instancePage.getTotalElements());
        result.put("totalPages", instancePage.getTotalPages());
        result.put("currentPage", instancePage.getNumber());
        result.put("pageSize", instancePage.getSize());
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/my/pending")
    public ResponseEntity<ApiResponse<List<FormInstance>>> getMyPendingForms(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        List<FormInstance> instances = formInstanceService.findBySubmitterAndStatus(user, WorkflowStatus.IN_PROGRESS);
        instances.addAll(formInstanceService.findBySubmitterAndStatus(user, WorkflowStatus.PENDING));
        return ResponseEntity.ok(ApiResponse.success(instances));
    }

    @GetMapping("/my/drafts")
    public ResponseEntity<ApiResponse<List<FormInstance>>> getMyDrafts(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        List<FormInstance> instances = formInstanceService.findBySubmitterAndStatus(user, WorkflowStatus.DRAFT);
        return ResponseEntity.ok(ApiResponse.success(instances));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<FormInstance>>> getAllForms() {
        List<FormInstance> instances = formInstanceService.findByStatus(WorkflowStatus.IN_PROGRESS);
        return ResponseEntity.ok(ApiResponse.success(instances));
    }

    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllFormsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<FormInstance> instancePage = formInstanceService.findByStatus(WorkflowStatus.IN_PROGRESS, pageable);
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", instancePage.getContent());
        result.put("totalElements", instancePage.getTotalElements());
        result.put("totalPages", instancePage.getTotalPages());
        result.put("currentPage", instancePage.getNumber());
        result.put("pageSize", instancePage.getSize());
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FormInstance>> getById(@PathVariable Long id) {
        return formInstanceService.findById(id)
            .map(instance -> ResponseEntity.ok(ApiResponse.success(instance)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/no/{instanceNo}")
    public ResponseEntity<ApiResponse<FormInstance>> getByInstanceNo(@PathVariable String instanceNo) {
        return formInstanceService.findByInstanceNo(instanceNo)
            .map(instance -> ResponseEntity.ok(ApiResponse.success(instance)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/template/{templateId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<FormInstance>>> getByTemplate(@PathVariable Long templateId) {
        List<FormInstance> instances = formInstanceService.findByTemplateId(templateId);
        return ResponseEntity.ok(ApiResponse.success(instances));
    }

    @PostMapping("/draft")
    public ResponseEntity<ApiResponse<FormInstance>> createDraft(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Long templateId = body.get("templateId") != null 
                ? ((Number) body.get("templateId")).longValue() 
                : null;
            
            if (templateId == null) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("请指定表单模板", 400));
            }
            
            FormTemplate template = formTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("表单模板不存在"));
            
            @SuppressWarnings("unchecked")
            Map<String, Object> formData = (Map<String, Object>) body.get("formData");
            
            FormInstance instance = formInstanceService.createDraft(template, user, formData);
            return ResponseEntity.ok(ApiResponse.success("创建草稿成功", instance));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<FormInstance>> submit(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Long templateId = body.get("templateId") != null 
                ? ((Number) body.get("templateId")).longValue() 
                : null;
            
            if (templateId == null) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("请指定表单模板", 400));
            }
            
            FormTemplate template = formTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("表单模板不存在"));
            
            @SuppressWarnings("unchecked")
            Map<String, Object> formData = (Map<String, Object>) body.get("formData");
            
            FormInstance instance = formInstanceService.submit(template, user, formData);
            return ResponseEntity.ok(ApiResponse.success("提交成功", instance));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<FormInstance>> submitDraft(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> formData = body != null ? (Map<String, Object>) body.get("formData") : null;
            
            FormInstance instance = formInstanceService.submitDraft(id, formData);
            return ResponseEntity.ok(ApiResponse.success("提交成功", instance));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PutMapping("/{id}/draft")
    public ResponseEntity<ApiResponse<FormInstance>> updateDraft(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> formData = (Map<String, Object>) body.get("formData");
            
            FormInstance instance = formInstanceService.updateDraft(id, formData);
            return ResponseEntity.ok(ApiResponse.success("更新成功", instance));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable Long id) {
        try {
            formInstanceService.cancel(id);
            return ResponseEntity.ok(ApiResponse.success("取消成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFormInstance(@PathVariable Long id) {
        try {
            formInstanceService.delete(id);
            return ResponseEntity.ok(ApiResponse.success("删除成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }
}
