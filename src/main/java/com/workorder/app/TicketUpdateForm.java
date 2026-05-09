package com.workorder.app;

import jakarta.validation.constraints.NotBlank;

public class TicketUpdateForm {

    private Long assigneeId;
    private TicketStatus status;

    @NotBlank(message = "请输入处理记录")
    private String content;

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
