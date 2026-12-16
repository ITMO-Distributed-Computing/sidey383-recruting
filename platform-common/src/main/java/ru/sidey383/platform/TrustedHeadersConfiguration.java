package ru.sidey383.platform;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Configuration
public class TrustedHeadersConfiguration {
    @Bean
    public OncePerRequestFilter trustedIdentityFilter(
            @Value("${spring.application.name}") String service,
            @Value("${platform.internal-token}") String internalToken) {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                    throws ServletException, IOException {
                String path = request.getRequestURI();
                boolean health = path.startsWith("/actuator/health");
                boolean registration = "user-service".equals(service) && (
                        path.equals("/auth/login") || ("POST".equals(request.getMethod()) &&
                        (path.equals("/employers") || path.equals("/job-seekers"))));
                if (path.startsWith("/internal/")) {
                    String supplied = request.getHeader("X-Internal-Token");
                    if (internalToken.isBlank() || supplied == null || !MessageDigest.isEqual(
                            internalToken.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8))) {
                        response.sendError(401); return;
                    }
                } else if (!health && !registration && !path.startsWith("/actuator/")) {
                    try {
                        long id = Long.parseLong(request.getHeader("X-User-Id"));
                        String role = request.getHeader("X-User-Role");
                        if (id <= 0 || !("EMPLOYER".equals(role) || "JOB_SEEKER".equals(role)) ||
                                java.util.Collections.list(request.getHeaders("X-User-Id")).size() != 1 ||
                                java.util.Collections.list(request.getHeaders("X-User-Role")).size() != 1) throw new IllegalArgumentException();
                    } catch (IllegalArgumentException ex) {
                        response.sendError(401); return;
                    }
                }
                chain.doFilter(request, response);
            }
        };
    }
}
