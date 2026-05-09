package com.workorder.app;

import jakarta.servlet.http.HttpSession;

public final class SessionUser {

    public static final String KEY = "loginUser";

    private SessionUser() {
    }

    public static AppUser get(HttpSession session) {
        return (AppUser) session.getAttribute(KEY);
    }
}
