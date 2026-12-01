package com.lms.lms.api.dto;

import jakarta.validation.constraints.NotNull;

public record LmsCreateSubModuleRequest(
        @NotNull(message = "Name cannot be null")
        String name
) {
}
