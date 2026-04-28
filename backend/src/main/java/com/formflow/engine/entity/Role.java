package com.formflow.engine.entity;

import com.formflow.engine.common.RoleType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "roles")
public class Role extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private RoleType name;

    @Column
    private String description;

    @ManyToMany(mappedBy = "roles")
    private List<User> users = new ArrayList<>();
}