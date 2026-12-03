package com.lms.lms.api.dto;

public record StudentRegisterRequest(
        String keycloakId,
        String firstname,
        String lastname,
        String displayName,
        String email
) {
}
