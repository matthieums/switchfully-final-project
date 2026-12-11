package com.lms.lms.service;

import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.domain.LmsUser;
import com.lms.lms.exception.ForbiddenException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorizationServiceTest {

    @Mock private UserService userService;
    @Mock private LmsCoachService lmsCoachService;
    @Mock private StudentService studentService;

    @InjectMocks private AuthorizationService authorizationService;

    private static final Long CLASS_ID = 5L;

    private LmsClass lmsClass() {
        LmsClass c = new LmsClass("Java", null);
        c.setId(CLASS_ID);
        return c;
    }

    private LmsCoach coach(Long id) {
        LmsUser user = new LmsUser("kc-c" + id, "Co", "Ach", "coach", "c" + id + "@lms.com");
        user.setId(id);
        LmsCoach c = new LmsCoach.CoachBuilder().withUser(user).build();
        c.setId(id);
        return c;
    }

    private LmsStudent student(Long id) {
        LmsStudent s = new LmsStudent(new LmsUser("kc-s" + id, "Stu", "Dent", "stu", "s" + id + "@lms.com"));
        s.setId(id);
        return s;
    }

    @Nested
    @DisplayName("assertCanViewClassDetails")
    class AssertCanViewClassDetails {

        @Nested
        @DisplayName("as a coach")
        class AsCoach {

            @Test
            void teachingTheClass_isAllowed() {
                when(userService.currentUserId()).thenReturn(10L);
                when(userService.currentUserIsCoach()).thenReturn(true);
                when(lmsCoachService.getCoachesFromClass(CLASS_ID))
                        .thenReturn(List.of(coach(10L), coach(11L)));

                assertThatCode(() -> authorizationService.assertCanViewClassDetails(lmsClass()))
                        .doesNotThrowAnyException();
            }

            @Test
            void notTeachingTheClass_isForbidden() {
                when(userService.currentUserId()).thenReturn(12L);
                when(userService.currentUserIsCoach()).thenReturn(true);
                when(lmsCoachService.getCoachesFromClass(CLASS_ID))
                        .thenReturn(List.of(coach(10L)));

                assertThatThrownBy(() -> authorizationService.assertCanViewClassDetails(lmsClass()))
                        .isInstanceOf(ForbiddenException.class);
            }

            @Test
            void classWithoutCoaches_isForbidden() {
                when(userService.currentUserId()).thenReturn(10L);
                when(userService.currentUserIsCoach()).thenReturn(true);
                when(lmsCoachService.getCoachesFromClass(CLASS_ID)).thenReturn(List.of());

                assertThatThrownBy(() -> authorizationService.assertCanViewClassDetails(lmsClass()))
                        .isInstanceOf(ForbiddenException.class);
            }

            @Test
            void onlyChecksCoaches_notStudents() {
                when(userService.currentUserId()).thenReturn(10L);
                when(userService.currentUserIsCoach()).thenReturn(true);
                when(lmsCoachService.getCoachesFromClass(CLASS_ID)).thenReturn(List.of(coach(10L)));

                authorizationService.assertCanViewClassDetails(lmsClass());

                verifyNoInteractions(studentService);
            }

            @Test
            void studentIdMatchingDoesNotGrantAccess() {
                // a coach whose id equals a student's id in the class must not pass via the student list
                when(userService.currentUserId()).thenReturn(1L);
                when(userService.currentUserIsCoach()).thenReturn(true);
                when(lmsCoachService.getCoachesFromClass(CLASS_ID)).thenReturn(List.of(coach(10L)));

                assertThatThrownBy(() -> authorizationService.assertCanViewClassDetails(lmsClass()))
                        .isInstanceOf(ForbiddenException.class);
                verifyNoInteractions(studentService);
            }
        }

        @Nested
        @DisplayName("as a student")
        class AsStudent {

            @Test
            void inTheClass_isAllowed() {
                when(userService.currentUserId()).thenReturn(1L);
                when(userService.currentUserIsCoach()).thenReturn(false);
                when(userService.currentUserIsStudent()).thenReturn(true);
                when(studentService.getStudentsFromClass(CLASS_ID))
                        .thenReturn(List.of(student(1L), student(2L)));

                assertThatCode(() -> authorizationService.assertCanViewClassDetails(lmsClass()))
                        .doesNotThrowAnyException();
            }

            @Test
            void notInTheClass_isForbidden() {
                when(userService.currentUserId()).thenReturn(3L);
                when(userService.currentUserIsCoach()).thenReturn(false);
                when(userService.currentUserIsStudent()).thenReturn(true);
                when(studentService.getStudentsFromClass(CLASS_ID))
                        .thenReturn(List.of(student(1L)));

                assertThatThrownBy(() -> authorizationService.assertCanViewClassDetails(lmsClass()))
                        .isInstanceOf(ForbiddenException.class)
                        .hasMessage("You cannot view this class.");
            }

            @Test
            void onlyChecksStudents_notCoaches() {
                when(userService.currentUserId()).thenReturn(1L);
                when(userService.currentUserIsCoach()).thenReturn(false);
                when(userService.currentUserIsStudent()).thenReturn(true);
                when(studentService.getStudentsFromClass(CLASS_ID)).thenReturn(List.of(student(1L)));

                authorizationService.assertCanViewClassDetails(lmsClass());

                verifyNoInteractions(lmsCoachService);
            }
        }

        @Nested
        @DisplayName("as someone with neither role")
        class AsNobody {

            @Test
            void throwsIllegalState() {
                when(userService.currentUserId()).thenReturn(1L);
                when(userService.currentUserIsCoach()).thenReturn(false);
                when(userService.currentUserIsStudent()).thenReturn(false);

                assertThatThrownBy(() -> authorizationService.assertCanViewClassDetails(lmsClass()))
                        .isInstanceOf(IllegalStateException.class);

                verifyNoInteractions(lmsCoachService, studentService);
            }
        }

        @Test
        void userWithBothRoles_isTreatedAsCoach() {
            when(userService.currentUserId()).thenReturn(10L);
            when(userService.currentUserIsCoach()).thenReturn(true);
            when(lmsCoachService.getCoachesFromClass(CLASS_ID)).thenReturn(List.of(coach(10L)));

            assertThatCode(() -> authorizationService.assertCanViewClassDetails(lmsClass()))
                    .doesNotThrowAnyException();
            verifyNoInteractions(studentService);
        }
    }
}