package com.lms.lms.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CodelabUpdateRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Description name must be at most 100 characters")
        String name,

        @NotBlank(message = "Description is required")
        @Size(max = 50, message = "Description name must be at most 50 characters")
        @Schema(description = "Description of the codelab", example = "A basic introduction to Javascript")
        String description,

        @NotNull(message = "Submodule ID should not be null (empty list if there are none)")
        Set<Long> subModuleIds
) {
}

