package com.lms.lms.service;

import com.lms.lms.domain.LmsUser;
import com.lms.lms.exception.ForbiddenException;
import com.lms.lms.exception.UserNotFoundException;
import com.lms.lms.repository.LmsUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    private final LmsUserRepository users;
    private final LmsCoachService coachService;
    private final StudentService studentService;

    public UserService(LmsUserRepository users,
                       LmsCoachService coachService,
                       StudentService studentService
    ) {
        this.users = users;
        this.coachService = coachService;
        this.studentService = studentService;
    }

    public Long currentUserId() {
        return users.findIdByKeycloakId(currentAuthentication().getToken().getSubject())
                .orElseThrow(UserNotFoundException::new);
    }

    /** Creates the user (and coach/student rows) from the token if they are missing. */
    public void provisionCurrentUser() {
        JwtAuthenticationToken auth = currentAuthentication();
        Jwt jwt = auth.getToken();

        Long id = users.findIdByKeycloakId(jwt.getSubject())
                .orElseGet(() -> createFromJwt(jwt).getId());
        LmsUser user = users.getReferenceById(id);

        if (hasRole(auth, "ROLE_COACH"))   coachService.ensureCoach(user);
        if (hasRole(auth, "ROLE_STUDENT")) studentService.ensureStudent(user);
    }

    public JwtAuthenticationToken currentAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken token)) {
            throw new ForbiddenException("Invalid Authentication");
        }
        return token;
    }

    private LmsUser createFromJwt(Jwt jwt) {
        return users.save(new LmsUser(
                jwt.getSubject(),
                requiredClaim(jwt, "given_name"),
                requiredClaim(jwt, "family_name"),
                requiredClaim(jwt, "preferred_username"),
                requiredClaim(jwt, "email")));
    }

    private String requiredClaim(Jwt jwt, String claim) {
        String value = jwt.getClaimAsString(claim);
        if (value == null || value.isBlank()) {
            throw new ForbiddenException("Token is missing required claim: " + claim);
        }
        return value;
    }

    boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }

    public boolean currentUserIsCoach() {
        return hasRole(currentAuthentication(), "ROLE_COACH");
    }

    public boolean currentUserIsStudent() {
        return hasRole(currentAuthentication(), "ROLE_STUDENT");
    }
}