package com.resourcebooking.auth;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    public Long organizationId() {
        Jwt jwt = jwt();
        Number organizationId = jwt.getClaim("organizationId");
        return organizationId.longValue();
    }

    public Long userId() {
        Jwt jwt = jwt();
        Number userId = jwt.getClaim("userId");
        return userId.longValue();
    }

    public String role() {
        return jwt().getClaim("role");
    }

    private Jwt jwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (Jwt) authentication.getPrincipal();
    }
}