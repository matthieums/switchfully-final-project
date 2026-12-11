package com.lms.lms.service;

import com.lms.lms.domain.LmsUser;
import com.lms.lms.exception.ForbiddenException;
import com.lms.lms.exception.UserNotFoundException;
import com.lms.lms.repository.LmsUserRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private LmsUserRepository users;
    @Mock private LmsCoachService coachService;
    @Mock private StudentService studentService;
    @InjectMocks private UserService userService;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private Jwt.Builder jwtBuilder(String sub) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject(sub);
    }

    private Jwt fullJwt(String sub) {
        return jwtBuilder(sub)
                .claim("preferred_username", "ann")
                .claim("given_name", "Ann")
                .claim("family_name", "Lee")
                .claim("email", "ann@lms.com")
                .build();
    }

    private void authenticateAs(Jwt jwt, String... roles) {
        var authorities = Arrays.stream(roles).map(SimpleGrantedAuthority::new).toList();
        SecurityContextHolder.getContext()
                .setAuthentication(new JwtAuthenticationToken(jwt, authorities));
    }

    private LmsUser userWithId(Long id) {
        LmsUser user = new LmsUser("kc-1", "Ann", "Lee", "ann", "ann@lms.com");
        user.setId(id);
        return user;
    }

    @Test
    void currentUserId_returnsIdOfExistingUser() {
        authenticateAs(fullJwt("kc-1"), "ROLE_STUDENT");
        when(users.findIdByKeycloakId("kc-1")).thenReturn(Optional.of(7L));

        Assertions.assertThat(userService.currentUserId()).isEqualTo(7L);
    }

    @Test
    void currentUserId_throwsForbiddenWhenNotAuthenticated() {
        Assertions.assertThatThrownBy(() -> userService.currentUserId())
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void provision_existingUser_isNotCreatedAgain() {
        authenticateAs(fullJwt("kc-1"), "ROLE_STUDENT");
        LmsUser existing = userWithId(7L);
        when(users.findIdByKeycloakId("kc-1")).thenReturn(Optional.of(7L));
        when(users.getReferenceById(7L)).thenReturn(existing);

        userService.provisionCurrentUser();

        verify(users, never()).save(any());
        verify(studentService).ensureStudent(existing);
    }

    @Test
    void provision_unknownUser_isCreatedFromTokenClaims() {
        authenticateAs(fullJwt("kc-1"), "ROLE_STUDENT");
        when(users.findIdByKeycloakId("kc-1")).thenReturn(Optional.empty());
        when(users.save(any(LmsUser.class))).thenAnswer(inv -> {
            LmsUser u = inv.getArgument(0);
            u.setId(42L);
            return u;
        });
        when(users.getReferenceById(42L)).thenReturn(userWithId(42L));

        userService.provisionCurrentUser();

        ArgumentCaptor<LmsUser> saved = ArgumentCaptor.forClass(LmsUser.class);
        verify(users).save(saved.capture());
        Assertions.assertThat(saved.getValue().getKeycloakId()).isEqualTo("kc-1");
        Assertions.assertThat(saved.getValue().getFirstname()).isEqualTo("Ann");
        Assertions.assertThat(saved.getValue().getLastname()).isEqualTo("Lee");
        Assertions.assertThat(saved.getValue().getDisplayName()).isEqualTo("ann");
        Assertions.assertThat(saved.getValue().getEmail()).isEqualTo("ann@lms.com");
    }

    @Test
    void provision_coachRole_createsCoachOnly() {
        authenticateAs(fullJwt("kc-1"), "ROLE_COACH");
        LmsUser user = userWithId(1L);
        when(users.findIdByKeycloakId("kc-1")).thenReturn(Optional.of(1L));
        when(users.getReferenceById(1L)).thenReturn(user);

        userService.provisionCurrentUser();

        verify(coachService).ensureCoach(user);
        verify(studentService, never()).ensureStudent(any());
    }

    @Test
    void provision_studentRole_createsStudentOnly() {
        authenticateAs(fullJwt("kc-1"), "ROLE_STUDENT");
        LmsUser user = userWithId(1L);
        when(users.findIdByKeycloakId("kc-1")).thenReturn(Optional.of(1L));
        when(users.getReferenceById(1L)).thenReturn(user);

        userService.provisionCurrentUser();

        verify(studentService).ensureStudent(user);
        verify(coachService, never()).ensureCoach(any());
    }

    @Test
    void provision_bothRoles_createsBothProfiles() {
        authenticateAs(fullJwt("kc-1"), "ROLE_COACH", "ROLE_STUDENT");
        LmsUser user = userWithId(1L);
        when(users.findIdByKeycloakId("kc-1")).thenReturn(Optional.of(1L));
        when(users.getReferenceById(1L)).thenReturn(user);

        userService.provisionCurrentUser();

        verify(coachService).ensureCoach(user);
        verify(studentService).ensureStudent(user);
    }

    @Test
    void provision_noKnownRole_createsUserButNoProfile() {
        authenticateAs(fullJwt("kc-1"));
        when(users.findIdByKeycloakId("kc-1")).thenReturn(Optional.of(1L));
        when(users.getReferenceById(1L)).thenReturn(userWithId(1L));

        userService.provisionCurrentUser();

        verify(coachService, never()).ensureCoach(any());
        verify(studentService, never()).ensureStudent(any());
    }

    @Test
    void provision_unknownUser_withoutEmail_isRejectedAndNothingIsSaved() {
        Jwt noEmail = jwtBuilder("kc-2")
                .claim("preferred_username", "bob")
                .claim("given_name", "Bob")
                .claim("family_name", "Lee")
                .build();
        authenticateAs(noEmail, "ROLE_STUDENT");
        when(users.findIdByKeycloakId("kc-2")).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> userService.provisionCurrentUser())
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("email");

        verify(users, never()).save(any());
    }

    @Test
    void provision_throwsForbiddenWhenNotAuthenticated() {
        Assertions.assertThatThrownBy(() -> userService.provisionCurrentUser())
                .isInstanceOf(ForbiddenException.class);

        verify(users, never()).save(any());
    }

    @Test
    void currentUserIsCoach_trueWithCoachAuthority() {
        authenticateAs(fullJwt("kc-1"), "ROLE_COACH");
        Assertions.assertThat(userService.currentUserIsCoach()).isTrue();
    }

    @Test
    void currentUserIsCoach_falseWithStudentAuthority() {
        authenticateAs(fullJwt("kc-1"), "ROLE_STUDENT");
        Assertions.assertThat(userService.currentUserIsCoach()).isFalse();
    }

    @Test
    void currentUserIsStudent_trueWithStudentAuthority() {
        authenticateAs(fullJwt("kc-1"), "ROLE_STUDENT");
        Assertions.assertThat(userService.currentUserIsStudent()).isTrue();
    }

    @Test
    void currentUserIsStudent_falseWithCoachAuthority() {
        authenticateAs(fullJwt("kc-1"), "ROLE_COACH");
        Assertions.assertThat(userService.currentUserIsStudent()).isFalse();
    }

    @Test
    void roleHelpers_throwForbiddenWhenNotAuthenticated() {
        Assertions.assertThatThrownBy(() -> userService.currentUserIsCoach())
                .isInstanceOf(ForbiddenException.class);
        Assertions.assertThatThrownBy(() -> userService.currentUserIsStudent())
                .isInstanceOf(ForbiddenException.class);
    }
}