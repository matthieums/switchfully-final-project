package com.lms.lms.service;

import com.lms.lms.domain.LmsUser;
import com.lms.lms.exception.ForbiddenException;
import com.lms.lms.exception.UserNotFoundException;
import com.lms.lms.repository.LmsUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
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
                       StudentService studentService) {
        this.users = users;
        this.coachService = coachService;
        this.studentService = studentService;
    }


    public void provisionCurrentUser() {
        Jwt jwt = currentJwt();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        Long id = users.findIdByKeycloakId(jwt.getSubject())
                .orElseGet(() -> createFromJwt(jwt).getId());
        LmsUser user = users.getReferenceById(id);

        if (hasRole(auth, "ROLE_COACH"))   coachService.ensureCoach(user);
        if (hasRole(auth, "ROLE_STUDENT")) studentService.ensureStudent(user);
    }

    public Long currentUserId() {
        Jwt jwt = currentJwt();
        return users.findIdByKeycloakId(jwt.getSubject())
                .orElseThrow(UserNotFoundException::new);
    }

    private Jwt currentJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new ForbiddenException("Invalid Authentication");
        }
        return jwt;
    }

    private LmsUser createFromJwt(Jwt jwt) {
        String username = jwt.getClaimAsString("preferred_username");
        String first = jwt.getClaimAsString("given_name");
        String last = jwt.getClaimAsString("family_name");
        String email = jwt.getClaimAsString("email");

        LmsUser user = new LmsUser(
                jwt.getSubject(),
                first != null ? first : username,
                last != null ? last : "",
                username != null ? username : email,
                email);
        return users.save(user);
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }
}