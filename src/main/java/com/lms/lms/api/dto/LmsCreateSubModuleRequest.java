package com.lms.lms.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LmsCreateSubModuleRequest(
        @NotBlank(message = "name cannot be blank")
        @Size(max = 100, message = "Name cannot exceed 100 characters")
        String name
) {
}
