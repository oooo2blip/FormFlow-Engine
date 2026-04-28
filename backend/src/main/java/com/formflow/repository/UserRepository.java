package com.formflow.repository;

import com.formflow.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Boolean existsByUsername(String username);

    Boolean existsByEmail(String email);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.username = :username")
    Optional<User> findByUsernameWithRoles(@Param("username") String username);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.id = :id")
    Optional<User> findByIdWithRoles(@Param("id") Long id);

    List<User> findByDepartmentId(Long departmentId);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.roleType = 'APPROVER'")
    List<User> findAllApprovers();

    @EntityGraph(attributePaths = {"roles", "department"})
    Page<User> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"roles", "department"})
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN u.roles r WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR u.username LIKE %:keyword% OR u.realName LIKE %:keyword%)")
    Page<User> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @EntityGraph(attributePaths = {"roles", "department"})
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE " +
           "(:roleType IS NULL OR :roleType = '' OR r.roleType = :roleType)")
    Page<User> findByRoleType(@Param("roleType") String roleType, Pageable pageable);

    @EntityGraph(attributePaths = {"roles", "department"})
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR u.username LIKE %:keyword% OR u.realName LIKE %:keyword%) AND " +
           "(:roleType IS NULL OR :roleType = '' OR r.roleType = :roleType)")
    Page<User> findByKeywordAndRoleType(@Param("keyword") String keyword, 
                                          @Param("roleType") String roleType, 
                                          Pageable pageable);
}
