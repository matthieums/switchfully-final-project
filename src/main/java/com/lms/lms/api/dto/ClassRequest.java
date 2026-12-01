package com.lms.lms.api.dto;

import jakarta.validation.constraints.NotNull;

public record ClassRequest(
        @NotNull
        String name,
        @NotNull
        Long course_id
) {}