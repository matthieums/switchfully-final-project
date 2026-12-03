package com.lms.lms.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CodelabUpdateRequest(
        @NotBlank(message = "Naam mag niet leeg zijn")
        @Size(max = 100, message = "Naam mag maximaal 100 tekens bevatten")
        String name,

        @NotBlank(message = "Description is required")
        @Size(max = 50, message = "Description name must be at most 50 characters")
        @Schema(description = "Description of the codelab", example = "A basic introduction to Javascript")
        String description,

        @NotNull(message = "Submodule ID's mogen niet null zijn (gebruik een lege lijst indien geen)")
        Set<Long> subModuleIds
) {
}

