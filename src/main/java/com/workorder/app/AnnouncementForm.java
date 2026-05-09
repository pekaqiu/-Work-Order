package com.workorder.app;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AnnouncementForm {

    @NotBlank(message = "请输入公告标题")
    @Size(max = 100)
    private String title;

    @NotBlank(message = "请输入公告内容")
    @Size(max = 1000)
    private String content;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
