package com.lms.lms.api.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;

public record ClassCreateRequest(
        @NotNull
        String name,
        @Nullable
        Long courseId
) {}