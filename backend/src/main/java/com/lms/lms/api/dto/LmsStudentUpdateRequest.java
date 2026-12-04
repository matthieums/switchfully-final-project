package com.lms.lms.api.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.*;

public record LmsStudentUpdateRequest(
        @NotNull
        @Positive
        Long id,

        @NotBlank
        @Size(max = 100)
        String firstname,

        @NotBlank
        @Size(max = 100)
        String lastname,

        @NotBlank
        @Size(max = 100)
        String displayName,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @Positive
        @Nullable
        Long lmsClassId
) {}
