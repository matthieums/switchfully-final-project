package com.lms.lms.api.dto;

import java.util.List;

public record LmsCoachDetails(
        Long id,
        String firstname,
        String lastname,
        String displayName,
        String email,
        List<ClassResponse> lmsClasses
) {}