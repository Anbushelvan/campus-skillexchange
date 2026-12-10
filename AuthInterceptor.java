package com.campus.skill_exchange.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor for lightweight session-based authentication.
 * Verifies that a logged-in user exists in the HTTP session before accessing protected pages.
 * Beginner-friendly: Simple, clear, and easy to explain during interview without complex security filters.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login?error=Session expired. Please log in.");
            return false;
        }

        return true;
    }
}
