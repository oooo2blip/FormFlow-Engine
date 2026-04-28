package com.formflow.engine.common;

public enum FieldType {
    TEXT("文本输入"),
    NUMBER("数字输入"),
    SELECT("下拉选择"),
    DATE("日期选择"),
    RADIO("单选"),
    CHECKBOX("多选"),
    FILE("文件上传");

    private final String description;

    FieldType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}