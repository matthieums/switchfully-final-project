package com.lms.lms.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CodelabUpdateRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 50, message = "Name must be at most 50 characters")
        @Schema(description = "Name of the codelad", example = "Javascript basics")
        String name,

        @NotBlank(message = "Description is required")
        @Size(max = 50, message = "Description name must be at most 50 characters")
        @Schema(description = "Description of the codelab", example = "A basic introduction to Javascript")
        String description
) {
}

