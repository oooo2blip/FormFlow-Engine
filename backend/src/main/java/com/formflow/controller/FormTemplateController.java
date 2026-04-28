package com.formflow.controller;

import com.formflow.dto.ApiResponse;
import com.formflow.entity.FormTemplate;
import com.formflow.service.FormTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/form-templates")
public class FormTemplateController {

    @Autowired
    private FormTemplateService formTemplateService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<FormTemplate>>> getAll() {
        List<FormTemplate> templates = formTemplateService.findAllEnabled();
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<FormTemplate>>> getAllForAdmin() {
        List<FormTemplate> templates = formTemplateService.findAll();
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    @GetMapping("/published")
    public ResponseEntity<ApiResponse<List<FormTemplate>>> getPublished() {
        List<FormTemplate> templates = formTemplateService.findAllPublished();
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FormTemplate>> getById(@PathVariable Long id) {
        return formTemplateService.findById(id)
            .map(template -> ResponseEntity.ok(ApiResponse.success(template)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<FormTemplate>> getByCode(@PathVariable String code) {
        return formTemplateService.findByCode(code)
            .map(template -> ResponseEntity.ok(ApiResponse.success(template)))
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FormTemplate>> create(@RequestBody FormTemplate template) {
        try {
            FormTemplate created = formTemplateService.create(template);
            return ResponseEntity.ok(ApiResponse.success("创建成功", created));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FormTemplate>> update(@PathVariable Long id, @RequestBody FormTemplate template) {
        try {
            FormTemplate updated = formTemplateService.update(id, template);
            return ResponseEntity.ok(ApiResponse.success("更新成功", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        try {
            formTemplateService.delete(id);
            return ResponseEntity.ok(ApiResponse.success("删除成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FormTemplate>> publish(@PathVariable Long id) {
        try {
            FormTemplate template = formTemplateService.publish(id);
            return ResponseEntity.ok(ApiResponse.success("发布成功", template));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/{id}/unpublish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FormTemplate>> unpublish(@PathVariable Long id) {
        try {
            FormTemplate template = formTemplateService.unpublish(id);
            return ResponseEntity.ok(ApiResponse.success("取消发布成功", template));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/{id}/enable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FormTemplate>> enable(@PathVariable Long id) {
        try {
            FormTemplate template = formTemplateService.enable(id);
            return ResponseEntity.ok(ApiResponse.success("启用成功", template));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/{id}/disable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FormTemplate>> disable(@PathVariable Long id) {
        try {
            FormTemplate template = formTemplateService.disable(id);
            return ResponseEntity.ok(ApiResponse.success("禁用成功", template));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }
}
