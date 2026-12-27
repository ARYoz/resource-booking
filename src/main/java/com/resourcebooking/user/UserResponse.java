package com.resourcebooking.user;

public record UserResponse(
        Long id,
        String email,
        String role,
        Long organizationId
) {
}