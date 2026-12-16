package ru.sidey383.platform;

import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

/** Identity is trusted only behind the ingress and cluster NetworkPolicies. */
public record Actor(long id, String role) {
    public static Actor current() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing identity");
        }
        var request = attributes.getRequest();
        try {
            long id = Long.parseLong(request.getHeader("X-User-Id"));
            String role = request.getHeader("X-User-Role");
            if (id <= 0 || !("EMPLOYER".equals(role) || "JOB_SEEKER".equals(role))) throw new IllegalArgumentException();
            return new Actor(id, role);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid identity");
        }
    }
    public void requireRole(String expected) {
        if (!expected.equals(role)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Role is not allowed");
    }
    public void requireOwner(Long owner) {
        if (owner == null || owner.longValue() != id) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not the resource owner");
    }
}
