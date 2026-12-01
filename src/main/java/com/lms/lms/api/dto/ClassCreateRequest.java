package com.lms.lms.api.dto;

import jakarta.validation.constraints.NotNull;

public record ClassCreateRequest(
        @NotNull
        String name,
        @NotNull
        Long courseId
) {}