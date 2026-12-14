package com.lms.lms.service;

import com.lms.lms.api.dto.LmsCourseCreateRequest;
import com.lms.lms.api.dto.LmsCourseUpdateRequest;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.exception.ConflictException;
import com.lms.lms.exception.CourseNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.LmsStudentRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.lms.lms.test_data.LmsCourseTestData.course;
import static com.lms.lms.test_data.LmsCourseTestData.javaCourse;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class LmsCourseServiceTest {

    private static final Long STUDENT_ID = 42L;

    @Mock
    private LmsCourseRepository courseRepository;

    @Mock
    private UserService userService;

    @Mock
    private LmsStudentRepository lmsStudentRepository;

    @InjectMocks
    private LmsCourseService lmsCourseService;

    // ---------------------------------------------------------------- findById

    @Nested
    class FindById {

        @Test
        void returnsTheCourse() {
            LmsCourse course = javaCourse();
            given(courseRepository.findById(5L)).willReturn(Optional.of(course));

            assertThat(lmsCourseService.findById(5L)).isSameAs(course);
        }

        @Test
        void throwsWhenCourseDoesNotExist() {
            given(courseRepository.findById(99L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> lmsCourseService.findById(99L))
                    .isInstanceOf(CourseNotFoundException.class);
        }
    }

    // ------------------------------------------------------------ createCourse

    @Nested
    class CreateCourse {

        @Test
        void savesANewCourseWithTheRequestedName() {
            given(courseRepository.save(any(LmsCourse.class)))
                    .willAnswer(invocation -> invocation.getArgument(0));

            lmsCourseService.createCourse(new LmsCourseCreateRequest("Java"));

            ArgumentCaptor<LmsCourse> captor = ArgumentCaptor.forClass(LmsCourse.class);
            then(courseRepository).should().save(captor.capture());
            assertThat(captor.getValue().getId()).isNull();
            assertThat(captor.getValue().getName()).isEqualTo("Java");
            assertThat(captor.getValue().getModules()).isEmpty();
        }

        @Test
        void returnsTheSavedCourse() {
            LmsCourse saved = course(7L, "Java");
            given(courseRepository.save(any(LmsCourse.class))).willReturn(saved);

            LmsCourse result = lmsCourseService.createCourse(new LmsCourseCreateRequest("Java"));

            assertThat(result).isSameAs(saved);
        }
    }

    // ------------------------------------------------------------ updateCourse

    @Nested
    class UpdateCourse {

        @Test
        void renamesTheExistingCourse() {
            LmsCourse existing = course(5L, "Old name");
            given(courseRepository.findById(5L)).willReturn(Optional.of(existing));

            LmsCourse result = lmsCourseService.updateCourse(5L, new LmsCourseUpdateRequest("New name"));

            assertThat(result).isSameAs(existing);
            assertThat(result.getName()).isEqualTo("New name");
        }

        @Test
        void doesNotCallSaveBecauseTheEntityIsManaged() {
            given(courseRepository.findById(5L)).willReturn(Optional.of(course(5L, "Old name")));

            lmsCourseService.updateCourse(5L, new LmsCourseUpdateRequest("New name"));

            then(courseRepository).should(never()).save(any());
        }

        @Test
        void throwsWhenCourseDoesNotExist() {
            given(courseRepository.findById(99L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> lmsCourseService.updateCourse(99L, new LmsCourseUpdateRequest("Name")))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessage("Course not found.");
        }
    }

    // ----------------------------------------------- getCourseOfCurrentStudent

    @Nested
    class GetCourseOfCurrentStudent {

        @Test
        void returnsTheCourseOfTheStudentsClass() {
            LmsCourse course = javaCourse();
            givenCurrentStudentInClassWithCourse(5L);
            given(courseRepository.findWithModulesById(5L)).willReturn(Optional.of(course));

            assertThat(lmsCourseService.getCourseOfCurrentStudent()).isSameAs(course);
        }

        @Test
        void throwsWhenStudentDoesNotExist() {
            given(userService.currentUserId()).willReturn(STUDENT_ID);
            given(lmsStudentRepository.findById(STUDENT_ID)).willReturn(Optional.empty());

            assertThatThrownBy(() -> lmsCourseService.getCourseOfCurrentStudent())
                    .isInstanceOf(NotFoundException.class)
                    .hasMessage("Student not found.");

            verifyNoInteractions(courseRepository);
        }

        @Test
        void throwsConflictWhenStudentHasNoClass() {
            LmsStudent student = mock(LmsStudent.class);
            given(student.getLmsClass()).willReturn(null);
            given(userService.currentUserId()).willReturn(STUDENT_ID);
            given(lmsStudentRepository.findById(STUDENT_ID)).willReturn(Optional.of(student));

            assertThatThrownBy(() -> lmsCourseService.getCourseOfCurrentStudent())
                    .isInstanceOf(ConflictException.class)
                    .hasMessage("Student does not belong to a class");

            verifyNoInteractions(courseRepository);
        }

        @Test
        void throwsWhenTheClassCourseDoesNotExist() {
            givenCurrentStudentInClassWithCourse(99L);
            given(courseRepository.findWithModulesById(99L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> lmsCourseService.getCourseOfCurrentStudent())
                    .isInstanceOf(NotFoundException.class)
                    .hasMessage("Course not found.");
        }

        @Test
        void usesFindWithModulesByIdAndNotPlainFindById() {
            givenCurrentStudentInClassWithCourse(5L);
            given(courseRepository.findWithModulesById(5L)).willReturn(Optional.of(javaCourse()));

            lmsCourseService.getCourseOfCurrentStudent();

            then(courseRepository).should(never()).findById(anyLong());
        }

        private void givenCurrentStudentInClassWithCourse(Long courseId) {
            LmsClass lmsClass = mock(LmsClass.class);
            given(lmsClass.getCourseId()).willReturn(courseId);

            LmsStudent student = mock(LmsStudent.class);
            given(student.getLmsClass()).willReturn(lmsClass);

            given(userService.currentUserId()).willReturn(STUDENT_ID);
            given(lmsStudentRepository.findById(STUDENT_ID)).willReturn(Optional.of(student));
        }
    }

    // ------------------------------------------------------------------ getAll

    @Nested
    class GetAll {

        @Test
        void returnsAllCourses() {
            List<LmsCourse> courses = List.of(course(1L, "Java"), course(2L, "Angular"));
            given(courseRepository.findAll()).willReturn(courses);

            assertThat(lmsCourseService.getAll()).isEqualTo(courses);
        }

        @Test
        void returnsEmptyListWhenThereAreNoCourses() {
            given(courseRepository.findAll()).willReturn(List.of());

            assertThat(lmsCourseService.getAll()).isEmpty();
        }
    }

    // -------------------------------------------------------------- getDetails

    @Nested
    class GetDetails {

        @Test
        void returnsTheCourse() {
            LmsCourse course = javaCourse();
            given(courseRepository.findById(5L)).willReturn(Optional.of(course));

            assertThat(lmsCourseService.getDetails(5L)).isSameAs(course);
            verifyNoInteractions(userService, lmsStudentRepository);
        }

        @Test
        void throwsWhenCourseDoesNotExist() {
            given(courseRepository.findById(99L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> lmsCourseService.getDetails(99L))
                    .isInstanceOf(CourseNotFoundException.class);
        }
    }
}