package com.resourcebooking.resource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateResourceRequest(
        @NotBlank String name,
        @NotBlank String type,
        @NotNull Long organizationId
) {
}