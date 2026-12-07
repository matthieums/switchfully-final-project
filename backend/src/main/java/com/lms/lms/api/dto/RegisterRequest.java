package com.lms.lms.api.dto;

public record RegisterRequest(
        String displayName,
        String email,
        String firstName,
        String lastName,
        String password
) {
}
