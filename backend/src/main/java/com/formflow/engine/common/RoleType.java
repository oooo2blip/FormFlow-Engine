package com.formflow.engine.common;

public enum RoleType {
    ADMIN("管理员"),
    APPROVER("审批人"),
    USER("普通用户");

    private final String description;

    RoleType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}