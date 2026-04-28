package com.formflow.controller;

import com.formflow.dto.ApiResponse;
import com.formflow.entity.WorkflowDefinition;
import com.formflow.service.WorkflowDefinitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/workflow-definitions")
public class WorkflowDefinitionController {

    @Autowired
    private WorkflowDefinitionService workflowDefinitionService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<WorkflowDefinition>>> getAll() {
        List<WorkflowDefinition> definitions = workflowDefinitionService.findAll();
        return ResponseEntity.ok(ApiResponse.success(definitions));
    }

    @GetMapping("/enabled")
    public ResponseEntity<ApiResponse<List<WorkflowDefinition>>> getEnabled() {
        List<WorkflowDefinition> definitions = workflowDefinitionService.findAllEnabled();
        return ResponseEntity.ok(ApiResponse.success(definitions));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkflowDefinition>> getById(@PathVariable Long id) {
        return workflowDefinitionService.findById(id)
            .map(definition -> ResponseEntity.ok(ApiResponse.success(definition)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<WorkflowDefinition>> getByCode(@PathVariable String code) {
        return workflowDefinitionService.findByCode(code)
            .map(definition -> ResponseEntity.ok(ApiResponse.success(definition)))
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowDefinition>> create(@RequestBody WorkflowDefinition definition) {
        try {
            WorkflowDefinition created = workflowDefinitionService.create(definition);
            return ResponseEntity.ok(ApiResponse.success("创建成功", created));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowDefinition>> update(@PathVariable Long id, @RequestBody WorkflowDefinition definition) {
        try {
            WorkflowDefinition updated = workflowDefinitionService.update(id, definition);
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
            workflowDefinitionService.delete(id);
            return ResponseEntity.ok(ApiResponse.success("删除成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/{id}/enable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowDefinition>> enable(@PathVariable Long id) {
        try {
            WorkflowDefinition definition = workflowDefinitionService.enable(id);
            return ResponseEntity.ok(ApiResponse.success("启用成功", definition));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }

    @PostMapping("/{id}/disable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowDefinition>> disable(@PathVariable Long id) {
        try {
            WorkflowDefinition definition = workflowDefinitionService.disable(id);
            return ResponseEntity.ok(ApiResponse.success("禁用成功", definition));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage(), 400));
        }
    }
}
