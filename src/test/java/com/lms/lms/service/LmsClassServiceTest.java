package com.lms.lms.service;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassCreatedResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsUser;
import com.lms.lms.exception.CourseNotFoundException;
import com.lms.lms.repository.LmsClassRepository;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LmsClassServiceTest {

    @Mock
    private LmsClassRepository classRepository;

    @Mock
    private LmsCourseRepository courseRepository;

    @Mock
    private LmsCourseService courseService;

    @Mock
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LmsClassService classService;

    @Test
    void shouldCreateClass() {
        // Arrange
        Long courseId = 1L;
        String className = "Java";

        LmsCourse course = mock(LmsCourse.class);
        when(course.getId()).thenReturn(courseId);

        ClassCreateRequest request =
                new ClassCreateRequest(className, courseId);

        when(courseService.findById(courseId))
                .thenReturn(course);

        when(classRepository.save(any(LmsClass.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ClassCreatedResponse response = classService.createClass(request);

        // Assert
        assertThat(response.getName()).isEqualTo(className);
        assertThat(response.getCourseId()).isEqualTo(courseId);

        verify(courseService).findById(courseId);
        verify(classRepository).save(any(LmsClass.class));
    }

    @Test
    void shouldPropagateExceptionWhenCourseDoesNotExist() {
        // Arrange
        Long courseId = 1L;

        ClassCreateRequest request =
                new ClassCreateRequest("Java", courseId);

        when(courseService.findById(courseId))
                .thenThrow(new CourseNotFoundException());

        // Act & Assert
        assertThatThrownBy(() -> classService.createClass(request))
                .isInstanceOf(CourseNotFoundException.class)
                .hasMessage("Course not found.");

        verify(classRepository, never()).save(any(LmsClass.class));
    }

    @Test
    void shouldSaveClassWithCorrectNameAndCourse() {
        // Arrange
        Long courseId = 1L;
        String className = "Java";

        LmsCourse course = mock(LmsCourse.class);

        when(courseService.findById(courseId))
                .thenReturn(course);

        when(userService.currentUserId())
                .thenReturn(1L);

        LmsCoach coach = new LmsCoach.CoachBuilder()
                .withId(1L)
                .build();

        when(userRepository.findById(1L))
                .thenReturn(coach);

        when(classRepository.save(any(LmsClass.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ClassCreateRequest request =
                new ClassCreateRequest(className, courseId);

        // Act
        classService.createClass(request);

        // Assert
        verify(classRepository).save(argThat(savedClass ->
                savedClass.getName().equals(className)
                        && savedClass.getCourse() == course
        ));
    }
}