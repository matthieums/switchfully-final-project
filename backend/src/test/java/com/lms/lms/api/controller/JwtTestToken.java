package com.lms.lms.api.controller;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.when;

public class JwtTestToken {

    public static String getToken(JwtDecoder jwtDecoder, String clientId, String keycloakId,
                                  String username, String... roles) {
        String tokenValue = "token-" + UUID.randomUUID();
        Jwt jwt = Jwt.withTokenValue(tokenValue)
                .header("alg", "none")
                .subject(keycloakId)                       // the "sub" claim
                .claim("preferred_username", username)
                .claim("email", username.contains("@") ? username : username + "@test.com")
                .claim("given_name", "Test")
                .claim("family_name", "User")
                .claim("name", "Test User")
                .claim("resource_access", Map.of(clientId, Map.of("roles", List.of(roles))))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();
        when(jwtDecoder.decode(tokenValue)).thenReturn(jwt);
        return tokenValue;
    }
}