package com.lms.lms.service;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassMemberResponse;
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

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.doThrow;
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
    @Mock private AuthorizationService authorizationService;   // new

    @InjectMocks
    private LmsClassService classService;

    // ---------- helpers ----------

    private LmsClass classWithId(Long id, String name, LmsCourse course) {
        LmsClass c = new LmsClass(name, course);
        c.setId(id);
        return c;
    }

    private LmsStudent student(Long id, String displayName) {
        LmsStudent s = new LmsStudent(new LmsUser(
                "kc-" + id, "First", "Last", displayName, "s" + id + "@lms.com"));
        s.setId(id);
        return s;
    }

    private LmsCoach coach(Long id) {
        LmsUser user = new LmsUser("kc-c" + id, "Co", "Ach", "Coach " + id, "c" + id + "@lms.com");
        user.setId(id);
        LmsCoach c = new LmsCoach.CoachBuilder().withUser(user).build();
        c.setId(id);
        return c;
    }

    /** Stubs the class and its members. The access check is a void mock: it allows by default. */
    private void givenClass(LmsClass c, List<LmsStudent> students, List<LmsCoach> coaches) {
        when(classRepository.findById(c.getId())).thenReturn(Optional.of(c));
        when(studentService.getStudentsFromClass(c.getId())).thenReturn(students);
        when(lmsCoachService.getCoachesFromClass(c.getId())).thenReturn(coaches);
    }

    // ---------- createClass (unchanged) ----------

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
        @DisplayName("when access is allowed")
        class WhenAllowed {

            @Test
            void returnsClassWithItsStudentsAndCoaches() {
                LmsClass c = classWithId(5L, "Java", null);
                givenClass(c,
                        List.of(student(1L, "Annie"), student(2L, "Bobby")),
                        List.of(coach(10L)));

                ClassOverviewResponse response = classService.classOverview(5L);

                assertThat(response.name()).isEqualTo("Java");
                assertThat(response.students())
                        .extracting(ClassMemberResponse::id, ClassMemberResponse::displayName)
                        .containsExactly(tuple(1L, "Annie"), tuple(2L, "Bobby"));
                assertThat(response.coaches())
                        .extracting(ClassMemberResponse::id, ClassMemberResponse::displayName)
                        .containsExactly(tuple(10L, "Coach 10"));
            }

            @Test
            void returnsEmptyListsWhenClassHasNoMembers() {
                LmsClass c = classWithId(5L, "Java", null);
                givenClass(c, List.of(), List.of());

                ClassOverviewResponse response = classService.classOverview(5L);

                assertThat(response.students()).isEmpty();
                assertThat(response.coaches()).isEmpty();
            }

            @Test
            void includesCourseIdWhenClassHasACourse() {
                LmsCourse course = mock(LmsCourse.class);
                when(course.getId()).thenReturn(9L);
                LmsClass c = classWithId(5L, "Java", course);
                givenClass(c, List.of(), List.of());

                assertThat(classService.classOverview(5L).course().id()).isEqualTo(9L);
            }

            @Test
            void hasNullCourseIdWhenClassHasNoCourse() {
                LmsClass c = classWithId(5L, "Java", null);
                givenClass(c, List.of(), List.of());

                assertThat(classService.classOverview(5L).course()).isNull();
            }

            @Test
            void checksAccessForTheLoadedClass() {
                LmsClass c = classWithId(5L, "Java", null);
                givenClass(c, List.of(), List.of());

                classService.classOverview(5L);

                verify(authorizationService).assertCanViewClassDetails(c);
            }
        }

        @Nested
        @DisplayName("when access is denied")
        class WhenDenied {

            @Test
            void propagatesForbiddenAndLoadsNoMembers() {
                LmsClass c = classWithId(5L, "Java", null);
                when(classRepository.findById(5L)).thenReturn(Optional.of(c));
                doThrow(new ForbiddenException("You cannot view this class."))
                        .when(authorizationService).assertCanViewClassDetails(c);

                assertThatThrownBy(() -> classService.classOverview(5L))
                        .isInstanceOf(ForbiddenException.class)
                        .hasMessage("You cannot view this class.");

                verifyNoInteractions(studentService, lmsCoachService);
            }
        }

        @Test
        void unknownClassThrowsBeforeAnyAccessCheck() {
            when(classRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> classService.classOverview(99L))
                    .isInstanceOf(LmsClassNotFoundException.class);

            verifyNoInteractions(authorizationService, studentService, lmsCoachService);
        }
    }
}