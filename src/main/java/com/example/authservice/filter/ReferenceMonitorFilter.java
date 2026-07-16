package com.example.authservice.filter;

import com.example.authservice.service.SessionManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class ReferenceMonitorFilter extends OncePerRequestFilter {

    private final SessionManager sessionManager;

    public ReferenceMonitorFilter(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // /auth/login è pubblica, lascia passare
        if (path.equals("/auth/login")) {
            filterChain.doFilter(request, response);
            return;
        }

        String sessionId = request.getHeader("X-Session-Id");

        if (sessionId == null || !sessionManager.isValid(sessionId)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Sessione non valida o assente\"}");
            return;
        }

        // sessione valida → lascia passare
        filterChain.doFilter(request, response);
    }
}