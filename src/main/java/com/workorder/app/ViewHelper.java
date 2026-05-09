package com.workorder.app;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

@Component("viewHelper")
public class ViewHelper {

    public AppUser currentUser(HttpSession session) {
        return SessionUser.get(session);
    }

    public boolean hasRole(HttpSession session, String role) {
        AppUser user = SessionUser.get(session);
        return user != null && user.getRole().name().equals(role);
    }
}
