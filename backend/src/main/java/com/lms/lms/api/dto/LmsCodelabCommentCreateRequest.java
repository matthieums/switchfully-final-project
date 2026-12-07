package com.lms.lms.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LmsCodelabCommentCreateRequest(
        @NotBlank(message = "Message is required")
        @Size(max = 250, message = "Message name must be at most 250 characters")
        @Schema(description = "Message of the codelab", example = "A basic introduction to Javascript")
        String message
) {
}

