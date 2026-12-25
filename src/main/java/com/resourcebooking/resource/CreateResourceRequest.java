package com.resourcebooking.resource;
import jakarta.validation.constraints.NotBlank;

public record CreateResourceRequest(
        @NotBlank String name,
        @NotBlank String type
) {
}