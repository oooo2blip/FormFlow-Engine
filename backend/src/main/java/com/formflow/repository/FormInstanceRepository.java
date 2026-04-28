package com.formflow.repository;

import com.formflow.entity.FormInstance;
import com.formflow.entity.User;
import com.formflow.enums.WorkflowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FormInstanceRepository extends JpaRepository<FormInstance, Long> {

    Optional<FormInstance> findByInstanceNo(String instanceNo);

    List<FormInstance> findBySubmitterOrderByCreatedAtDesc(User submitter);

    Page<FormInstance> findBySubmitterOrderByCreatedAtDesc(User submitter, Pageable pageable);

    List<FormInstance> findByStatus(WorkflowStatus status);

    Page<FormInstance> findByStatus(WorkflowStatus status, Pageable pageable);

    List<FormInstance> findBySubmitterAndStatus(User submitter, WorkflowStatus status);

    Page<FormInstance> findBySubmitterAndStatus(User submitter, WorkflowStatus status, Pageable pageable);

    @Query("SELECT f FROM FormInstance f WHERE f.submitter.id = :submitterId " +
           "AND f.createdAt BETWEEN :startDate AND :endDate ORDER BY f.createdAt DESC")
    List<FormInstance> findBySubmitterIdAndDateRange(
        @Param("submitterId") Long submitterId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT f FROM FormInstance f WHERE f.status = :status " +
           "AND f.createdAt BETWEEN :startDate AND :endDate ORDER BY f.createdAt DESC")
    List<FormInstance> findByStatusAndDateRange(
        @Param("status") WorkflowStatus status,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT f FROM FormInstance f WHERE f.template.id = :templateId ORDER BY f.createdAt DESC")
    List<FormInstance> findByTemplateId(@Param("templateId") Long templateId);

    @Query("SELECT f FROM FormInstance f WHERE f.submitter.department.id = :departmentId ORDER BY f.createdAt DESC")
    List<FormInstance> findByDepartmentId(@Param("departmentId") Long departmentId);
}
