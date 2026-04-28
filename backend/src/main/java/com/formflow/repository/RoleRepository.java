package com.formflow.repository;

import com.formflow.entity.Role;
import com.formflow.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByRoleType(RoleType roleType);

    Boolean existsByRoleType(RoleType roleType);
}
