package com.formflow.engine.repository;

import com.formflow.engine.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findByParentId(Long parentId);

    @Query("SELECT d FROM Department d WHERE d.parent IS NULL")
    List<Department> findRootDepartments();

    Optional<Department> findByName(String name);
}