package com.krct.cab.config;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SessionInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession(false);
        
        if (uri.startsWith("/user_dashboard") || uri.startsWith("/user_history") || uri.startsWith("/user_complete") || uri.startsWith("/user_cancel")) {
            if (session == null || session.getAttribute("user_id") == null) {
                response.sendRedirect("/user_login");
                return false;
            }
        }
        if (uri.startsWith("/driver_dashboard") || uri.startsWith("/driver_history")) {
            if (session == null || session.getAttribute("driver_id") == null) {
                response.sendRedirect("/driver_login");
                return false;
            }
        }
        if (uri.startsWith("/admin_dashboard")) {
            if (session == null || session.getAttribute("admin") == null) {
                response.sendRedirect("/admin_login");
                return false;
            }
        }
        return true;
    }
}
