package com.lms.lms.api.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateLmsSubModuleRequest(
        @NotBlank(message = "Name cannot be blank")
        String newName
) {
}
