package com.formflow.engine.common;

public enum ProcessStatus {
    PENDING("进行中"),
    COMPLETED("已完成"),
    REJECTED("被拒绝"),
    CANCELLED("已取消");

    private final String description;

    ProcessStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}