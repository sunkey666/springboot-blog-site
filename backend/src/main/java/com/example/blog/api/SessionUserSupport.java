package com.example.blog.api;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

@Component
public class SessionUserSupport {

    public static final String SESSION_KEY = "LOGIN_USER_ID";

    public Long currentUserIdOrNull(HttpSession session) {
        Object userId = session.getAttribute(SESSION_KEY);
        if (userId instanceof Long id) {
            return id;
        }
        return null;
    }

    public Long requiredUserId(HttpSession session) {
        Long userId = currentUserIdOrNull(session);
        if (userId == null) {
            throw new UnauthorizedException("请先登录");
        }
        return userId;
    }
}
