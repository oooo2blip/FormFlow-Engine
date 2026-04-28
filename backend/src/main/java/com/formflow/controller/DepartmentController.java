package com.formflow.controller;

import com.formflow.dto.ApiResponse;
import com.formflow.entity.Department;
import com.formflow.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Department>>> getAllDepartments() {
        List<Department> departments = departmentService.findAll();
        return ResponseEntity.ok(ApiResponse.success(departments));
    }

    @GetMapping("/tree")
    public ResponseEntity<ApiResponse<List<Department>>> getDepartmentTree() {
        List<Department> tree = departmentService.buildTree();
        return ResponseEntity.ok(ApiResponse.success(tree));
    }

    @GetMapping("/roots")
    public ResponseEntity<ApiResponse<List<Department>>> getRootDepartments() {
        List<Department> departments = departmentService.findAllRoots();
        return ResponseEntity.ok(ApiResponse.success(departments));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Department>> getDepartmentById(@PathVariable Long id) {
        return departmentService.findById(id)
            .map(dept -> ResponseEntity.ok(ApiResponse.success(dept)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<Department>> getDepartmentByCode(@PathVariable String code) {
        return departmentService.findByCode(code)
            .map(dept -> ResponseEntity.ok(ApiResponse.success(dept)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{parentId}/children")
    public ResponseEntity<ApiResponse<List<Department>>> getChildren(@PathVariable Long parentId) {
        List<Department> children = departmentService.findByParentId(parentId);
        return ResponseEntity.ok(ApiResponse.success(children));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Department>> createDepartment(@RequestBody DepartmentCreateRequest request) {
        try {
            Department department = new Department();
            department.setName(request.getName());
            department.setCode(request.getCode());
            department.setDescription(request.getDescription());
            department.setSortOrder(request.getSortOrder());
            
            Department created = departmentService.create(department, request.getParentId());
            return ResponseEntity.ok(ApiResponse.success(created));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Department>> updateDepartment(@PathVariable Long id, @RequestBody DepartmentUpdateRequest request) {
        try {
            Department departmentDto = new Department();
            departmentDto.setName(request.getName());
            departmentDto.setDescription(request.getDescription());
            departmentDto.setSortOrder(request.getSortOrder());
            
            Department updated = departmentService.update(id, departmentDto, request.getParentId());
            return ResponseEntity.ok(ApiResponse.success(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable Long id) {
        try {
            departmentService.delete(id);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/enable")
    public ResponseEntity<ApiResponse<Department>> enableDepartment(@PathVariable Long id) {
        try {
            Department department = departmentService.enable(id);
            return ResponseEntity.ok(ApiResponse.success(department));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/disable")
    public ResponseEntity<ApiResponse<Department>> disableDepartment(@PathVariable Long id) {
        try {
            Department department = departmentService.disable(id);
            return ResponseEntity.ok(ApiResponse.success(department));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    public static class DepartmentCreateRequest {
        private String name;
        private String code;
        private String description;
        private Long parentId;
        private Integer sortOrder;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Long getParentId() { return parentId; }
        public void setParentId(Long parentId) { this.parentId = parentId; }
        public Integer getSortOrder() { return sortOrder; }
        public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    }

    public static class DepartmentUpdateRequest {
        private String name;
        private String description;
        private Long parentId;
        private Integer sortOrder;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Long getParentId() { return parentId; }
        public void setParentId(Long parentId) { this.parentId = parentId; }
        public Integer getSortOrder() { return sortOrder; }
        public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    }
}
