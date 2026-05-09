package com.workorder.app;

public enum RoleType {
    USER("普通用户"),
    ENGINEER("运维人员"),
    ADMIN("系统管理员");

    private final String label;

    RoleType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
