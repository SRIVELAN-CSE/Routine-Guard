package com.routineguard.service;

import com.routineguard.entity.Admin;
import com.routineguard.entity.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class SessionService {

    public static final String USER_ID = "loggedInUserId";
    public static final String USER_NAME = "loggedInUserName";
    public static final String ADMIN_ID = "loggedInAdminId";
    public static final String ADMIN_NAME = "loggedInAdminName";

    public void setUserSession(HttpSession session, User user) {
        session.setAttribute(USER_ID, user.getId());
        session.setAttribute(USER_NAME, user.getFullName());
    }

    public void setAdminSession(HttpSession session, Admin admin) {
        session.setAttribute(ADMIN_ID, admin.getId());
        session.setAttribute(ADMIN_NAME, admin.getFullName());
    }

    public Long getCurrentUserId(HttpSession session) {
        Object value = session.getAttribute(USER_ID);
        return value instanceof Long ? (Long) value : null;
    }

    public Long getCurrentAdminId(HttpSession session) {
        Object value = session.getAttribute(ADMIN_ID);
        return value instanceof Long ? (Long) value : null;
    }

    public String getCurrentUserName(HttpSession session) {
        Object value = session.getAttribute(USER_NAME);
        return value != null ? value.toString() : null;
    }

    public String getCurrentAdminName(HttpSession session) {
        Object value = session.getAttribute(ADMIN_NAME);
        return value != null ? value.toString() : null;
    }

    public boolean isUserLoggedIn(HttpSession session) {
        return getCurrentUserId(session) != null;
    }

    public boolean isAdminLoggedIn(HttpSession session) {
        return getCurrentAdminId(session) != null;
    }

    public void clear(HttpSession session) {
        session.removeAttribute(USER_ID);
        session.removeAttribute(USER_NAME);
        session.removeAttribute(ADMIN_ID);
        session.removeAttribute(ADMIN_NAME);
    }
}
