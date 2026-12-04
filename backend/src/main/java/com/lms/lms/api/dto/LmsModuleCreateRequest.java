package com.lms.lms.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LmsModuleCreateRequest(
    @NotBlank
    @Size(max = 100)
    String name
) {}
