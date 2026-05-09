package com.workorder.app;

public enum TicketStatus {
    CREATED("待受理"),
    ASSIGNED("已分派"),
    PROCESSING("处理中"),
    RESOLVED("已解决"),
    CLOSED("已关闭");

    private final String label;

    TicketStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
