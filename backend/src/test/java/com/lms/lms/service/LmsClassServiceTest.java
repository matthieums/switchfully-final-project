package com.lms.lms.service;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassOverviewResponse;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.domain.LmsUser;
import com.lms.lms.exception.CourseNotFoundException;
import com.lms.lms.exception.ForbiddenException;
import com.lms.lms.exception.LmsClassNotFoundException;
import com.lms.lms.repository.LmsClassRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LmsClassServiceTest {

    @Mock private LmsClassRepository classRepository;
    @Mock private LmsCourseService courseService;
    @Mock private UserService userService;
    @Mock private LmsCoachService lmsCoachService;
    @Mock private StudentService studentService;

    @InjectMocks
    private LmsClassService classService;

    // ---------- helpers ----------

    private LmsClass classWithId(Long id, String name, LmsCourse course) {
        LmsClass c = new LmsClass(name, course);
        c.setId(id);
        return c;
    }

    private LmsStudent student(Long id, String email) {
        LmsStudent s = new LmsStudent(new LmsUser("kc-" + id, "First", "Last", "First", email));
        s.setId(id);
        return s;
    }

    private LmsCoach coach(Long id) {
        LmsUser user = new LmsUser("kc-c" + id, "Co", "Ach", "coach", "c" + id + "@lms.com");
        user.setId(id);
        LmsCoach c = new LmsCoach.CoachBuilder().withUser(user).build();
        c.setId(id);
        return c;
    }

    private void actingAsCoach(Long userId) {
        when(userService.currentUserId()).thenReturn(userId);
        when(userService.currentUserIsCoach()).thenReturn(true);
    }

    private void actingAsStudent(Long userId) {
        when(userService.currentUserId()).thenReturn(userId);
        when(userService.currentUserIsCoach()).thenReturn(false);
    }

    /** Stubs the class and its members, as loaded by classOverview. */
    private void givenClass(LmsClass c, List<LmsStudent> students, List<LmsCoach> coaches) {
        when(classRepository.findById(c.getId())).thenReturn(Optional.of(c));
        when(studentService.getStudentsFromClass(c.getId())).thenReturn(students);
        when(lmsCoachService.getCoachesFromClass(c.getId())).thenReturn(coaches);
    }

    // ---------- createClass ----------

    @Nested
    @DisplayName("createClass")
    class CreateClass {

        @Test
        void shouldCreateClass() {
            String className = "Java";
            LmsCoach coach = new LmsCoach.CoachBuilder().withId(1L).build();
            ClassCreateRequest request = new ClassCreateRequest(className, null);

            when(userService.currentUserId()).thenReturn(1L);
            when(lmsCoachService.findById(1L)).thenReturn(coach);
            when(classRepository.save(any(LmsClass.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            ClassResponse response = classService.createClass(request);

            assertThat(response.getName()).isEqualTo(className);
            verify(classRepository).save(any(LmsClass.class));
        }

        @Test
        void shouldPropagateExceptionWhenCourseDoesNotExist() {
            Long courseId = 1L;
            ClassCreateRequest request = new ClassCreateRequest("Java", courseId);

            when(courseService.findById(courseId)).thenThrow(new CourseNotFoundException());

            assertThatThrownBy(() -> classService.createClass(request))
                    .isInstanceOf(CourseNotFoundException.class)
                    .hasMessage("Course not found.");

            verify(classRepository, never()).save(any(LmsClass.class));
        }

        @Test
        void shouldSaveClassWithCorrectNameAndCourse() {
            Long courseId = 1L;
            String className = "Java";
            LmsCoach coach = new LmsCoach.CoachBuilder().withId(1L).build();
            LmsCourse course = mock(LmsCourse.class);

            when(courseService.findById(courseId)).thenReturn(course);
            when(userService.currentUserId()).thenReturn(1L);
            when(lmsCoachService.findById(1L)).thenReturn(coach);
            when(classRepository.save(any(LmsClass.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            classService.createClass(new ClassCreateRequest(className, courseId));

            verify(classRepository).save(argThat(savedClass ->
                    savedClass.getName().equals(className)
                            && savedClass.getCourse() == course));
        }
    }

    // ---------- classOverview ----------

    @Nested
    @DisplayName("classOverview")
    class ClassOverview {

        @Nested
        @DisplayName("as a coach of the class")
        class AsCoachOfTheClass {

            @Test
            void returnsClassWithItsStudentsAndCoaches() {
                LmsClass c = classWithId(5L, "Java", null);
                givenClass(c,
                        List.of(student(1L, "ann@lms.com"), student(2L, "bob@lms.com")),
                        List.of(coach(10L)));
                actingAsCoach(10L);

                ClassOverviewResponse response = classService.classOverview(5L);

                assertThat(response.name()).isEqualTo("Java");
                assertThat(response.students()).hasSize(2);
                assertThat(response.students())
                        .extracting(s -> s.email())
                        .containsExactly("ann@lms.com", "bob@lms.com");
                assertThat(response.coaches()).hasSize(1);
            }

            @Test
            void returnsEmptyListsWhenClassHasNoStudents() {
                LmsClass c = classWithId(5L, "Java", null);
                givenClass(c, List.of(), List.of(coach(10L)));
                actingAsCoach(10L);

                ClassOverviewResponse response = classService.classOverview(5L);

                assertThat(response.students()).isEmpty();
                assertThat(response.coaches()).hasSize(1);
            }

            @Test
            void includesCourseIdWhenClassHasACourse() {
                LmsCourse course = mock(LmsCourse.class);
                when(course.getId()).thenReturn(9L);
                LmsClass c = classWithId(5L, "Java", course);
                givenClass(c, List.of(), List.of(coach(10L)));
                actingAsCoach(10L);

                assertThat(classService.classOverview(5L).courseId()).isEqualTo(9L);
            }

            @Test
            void hasNullCourseIdWhenClassHasNoCourse() {
                LmsClass c = classWithId(5L, "Java", null);
                givenClass(c, List.of(), List.of(coach(10L)));
                actingAsCoach(10L);

                assertThat(classService.classOverview(5L).courseId()).isNull();
            }
        }

        @Nested
        @DisplayName("as a student")
        class AsStudent {

            @Test
            void inTheClassGetsTheOverview() {
                LmsClass c = classWithId(5L, "Java", null);
                givenClass(c, List.of(student(1L, "ann@lms.com")), List.of(coach(10L)));
                actingAsStudent(1L);

                ClassOverviewResponse response = classService.classOverview(5L);

                assertThat(response.name()).isEqualTo("Java");
                assertThat(response.students()).hasSize(1);
            }

            @Test
            void notInTheClassIsForbidden() {
                LmsClass c = classWithId(5L, "Java", null);
                givenClass(c, List.of(student(1L, "ann@lms.com")), List.of(coach(10L)));
                actingAsStudent(2L);

                assertThatThrownBy(() -> classService.classOverview(5L))
                        .isInstanceOf(ForbiddenException.class);
            }

            @Test
            void whoIsNotAStudentOfTheClassButHasACoachIdIsStillForbidden() {
                // a student id that only matches a coach of the class must not grant access
                LmsClass c = classWithId(5L, "Java", null);
                givenClass(c, List.of(student(1L, "ann@lms.com")), List.of(coach(10L)));
                actingAsStudent(10L);

                assertThatThrownBy(() -> classService.classOverview(5L))
                        .isInstanceOf(ForbiddenException.class);
            }
        }

        @Nested
        @DisplayName("as a coach not teaching the class")
        class AsOtherCoach {

            @Test
            void isForbidden() {
                LmsClass c = classWithId(5L, "Java", null);
                givenClass(c, List.of(student(1L, "ann@lms.com")), List.of(coach(10L)));
                actingAsCoach(11L);

                assertThatThrownBy(() -> classService.classOverview(5L))
                        .isInstanceOf(ForbiddenException.class);
            }
        }

        @Test
        void unknownClassThrowsBeforeAnyAccessCheck() {
            when(classRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> classService.classOverview(99L))
                    .isInstanceOf(LmsClassNotFoundException.class);

            verifyNoInteractions(studentService, lmsCoachService, userService);
        }
    }
}