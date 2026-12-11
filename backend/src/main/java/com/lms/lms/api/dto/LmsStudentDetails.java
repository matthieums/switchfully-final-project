package com.lms.lms.api.dto;


public record LmsStudentDetails(
        Long id,
        String firstname,
        String lastname,
        String displayName,
        String email,
        ClassResponse lmsClass
) {}