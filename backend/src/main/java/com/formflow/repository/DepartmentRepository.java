package com.formflow.repository;

import com.formflow.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByCode(String code);

    List<Department> findByParentIdIsNullOrderBySortOrder();

    List<Department> findByParentIdOrderBySortOrder(Long parentId);

    @Query("SELECT d FROM Department d LEFT JOIN FETCH d.children WHERE d.parent.id IS NULL ORDER BY d.sortOrder")
    List<Department> findAllRootWithChildren();

    @Query("SELECT d FROM Department d LEFT JOIN FETCH d.children WHERE d.id = :id")
    Optional<Department> findByIdWithChildren(@Param("id") Long id);

    Boolean existsByCode(String code);
}
