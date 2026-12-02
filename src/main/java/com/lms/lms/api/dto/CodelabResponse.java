package com.lms.lms.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CodelabResponse(
        Long id,
        String name,
        String description
) {
}
