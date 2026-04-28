package com.formflow.engine.common;

public enum ApprovalResult {
    APPROVED("通过"),
    REJECTED("拒绝");

    private final String description;

    ApprovalResult(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}