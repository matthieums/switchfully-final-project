package com.lms.lms.api.controller;

import com.lms.lms.api.dto.RegisterRequest;
import com.lms.lms.service.KeycloakAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class RegistrationController {

    private final KeycloakAdminService keycloak;
    RegistrationController(KeycloakAdminService keycloak) { this.keycloak = keycloak; }

    @PostMapping("/api/register")
    @ResponseStatus(HttpStatus.CREATED)
    void register(@Valid @RequestBody RegisterRequest request) {
        keycloak.createUser(request);
    }
}