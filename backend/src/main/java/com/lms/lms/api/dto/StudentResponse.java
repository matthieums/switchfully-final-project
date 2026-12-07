package com.lms.lms.api.dto;

public record StudentResponse(
    Long id,
    String firstname,
    String lastname,
    String displayName,
    String email,
    String lmsClassName
) {}
