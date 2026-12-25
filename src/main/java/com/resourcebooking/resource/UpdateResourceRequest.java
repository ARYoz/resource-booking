package com.resourcebooking.resource;
import jakarta.validation.constraints.NotBlank;


public record UpdateResourceRequest(@NotBlank String name,
        @NotBlank String type) {
}