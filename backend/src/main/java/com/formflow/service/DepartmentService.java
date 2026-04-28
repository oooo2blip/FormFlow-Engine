package com.formflow.service;

import com.formflow.entity.Department;
import com.formflow.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    public Department create(Department department, Long parentId) {
        if (departmentRepository.existsByCode(department.getCode())) {
            throw new RuntimeException("部门编码已存在");
        }
        
        if (parentId != null) {
            Department parent = departmentRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("父部门不存在"));
            department.setParent(parent);
        }
        
        department.setIsActive(true);
        
        return departmentRepository.save(department);
    }

    public Department update(Long id, Department departmentDto, Long parentId) {
        Department existing = departmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("部门不存在"));
        
        if (departmentDto.getName() != null) {
            existing.setName(departmentDto.getName());
        }
        
        if (departmentDto.getDescription() != null) {
            existing.setDescription(departmentDto.getDescription());
        }
        
        if (departmentDto.getSortOrder() != null) {
            existing.setSortOrder(departmentDto.getSortOrder());
        }
        
        if (parentId != null) {
            if (parentId.equals(id)) {
                throw new RuntimeException("不能将自己设置为父部门");
            }
            Department parent = departmentRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("父部门不存在"));
            
            List<Long> childIds = getAllChildIds(id);
            if (childIds.contains(parentId)) {
                throw new RuntimeException("不能将子部门设置为父部门");
            }
            
            existing.setParent(parent);
        } else if (parentId != null && parentId == 0) {
            existing.setParent(null);
        }
        
        return departmentRepository.save(existing);
    }

    private List<Long> getAllChildIds(Long parentId) {
        List<Long> result = new ArrayList<>();
        List<Department> children = departmentRepository.findByParentId(parentId);
        
        for (Department child : children) {
            result.add(child.getId());
            result.addAll(getAllChildIds(child.getId()));
        }
        
        return result;
    }

    public void delete(Long id) {
        Department department = departmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("部门不存在"));
        
        List<Department> children = departmentRepository.findByParentId(id);
        if (!children.isEmpty()) {
            throw new RuntimeException("请先删除子部门");
        }
        
        department.setIsDeleted(true);
        department.setIsActive(false);
        departmentRepository.save(department);
    }

    public Optional<Department> findById(Long id) {
        return departmentRepository.findById(id);
    }

    public Optional<Department> findByCode(String code) {
        return departmentRepository.findByCode(code);
    }

    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    public List<Department> findAllRoots() {
        return departmentRepository.findByParentIsNull();
    }

    public List<Department> findByParentId(Long parentId) {
        return departmentRepository.findByParentId(parentId);
    }

    public List<Department> buildTree() {
        List<Department> all = departmentRepository.findAll();
        return buildTree(all);
    }

    private List<Department> buildTree(List<Department> all) {
        List<Department> result = new ArrayList<>();
        
        for (Department dept : all) {
            if (dept.getParent() == null) {
                result.add(dept);
                fillChildren(dept, all);
            }
        }
        
        return result;
    }

    private void fillChildren(Department parent, List<Department> all) {
        List<Department> children = new ArrayList<>();
        
        for (Department dept : all) {
            if (dept.getParent() != null && dept.getParent().getId().equals(parent.getId())) {
                children.add(dept);
                fillChildren(dept, all);
            }
        }
        
        parent.setChildren(children);
    }

    public Department enable(Long id) {
        Department department = departmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("部门不存在"));
        
        department.setIsActive(true);
        
        return departmentRepository.save(department);
    }

    public Department disable(Long id) {
        Department department = departmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("部门不存在"));
        
        department.setIsActive(false);
        
        return departmentRepository.save(department);
    }
}
