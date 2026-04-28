package com.formflow.engine.repository;

import com.formflow.engine.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") com.formflow.engine.common.RoleType roleName);

    List<User> findByDepartmentId(Long departmentId);

    @Query("SELECT u FROM User u WHERE u.deleted = false")
    List<User> findAllActive();
}