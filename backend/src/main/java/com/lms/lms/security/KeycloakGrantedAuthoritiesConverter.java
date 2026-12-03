package com.lms.lms.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class KeycloakGrantedAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final String clientId;

    public KeycloakGrantedAuthoritiesConverter(String clientId) {
        this.clientId = clientId;
    }

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        // 1. Everything under "resource_access"
        Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
        if (resourceAccess == null) {
            return List.of();
        }

        // 2. Everything under our client, e.g. "petinder-api"
        if (!(resourceAccess.get(clientId) instanceof Map<?, ?> clientAccess)) {
            return List.of();
        }

        // 3. The "roles" list of that client
        if (!(clientAccess.get("roles") instanceof Collection<?> roles)) {
            return List.of();
        }

        // 4. Every role becomes a SimpleGrantedAuthority
        return roles.stream()
                .map(Object::toString)
                .<GrantedAuthority>map(SimpleGrantedAuthority::new)
                .toList();
    }
}
