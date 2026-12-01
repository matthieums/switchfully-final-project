package com.lms.lms.service;

import com.lms.lms.api.dto.ClassRequest;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.exception.CourseNotFoundException;
import com.lms.lms.repository.LmsClassRepository;
import com.lms.lms.repository.LmsCourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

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

    @InjectMocks
    private LmsClassService classService;

    @Test
    void shouldCreateClass() {
        // Arrange
        Long courseId = 1L;
        String className = "Java";

        LmsCourse course = mock(LmsCourse.class);
        when(course.getId()).thenReturn(courseId);

        ClassRequest request = new ClassRequest(className, courseId);

        when(courseRepository.findById(courseId))
                .thenReturn(Optional.of(course));

        when(classRepository.save(any(LmsClass.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ClassResponse response = classService.createClass(request);

        // Assert
        assertThat(response.getName()).isEqualTo(className);
        assertThat(response.getCourseId()).isEqualTo(courseId);

        verify(courseRepository).findById(courseId);
        verify(classRepository).save(any(LmsClass.class));
    }

    @Test
    void shouldThrowExceptionWhenCourseDoesNotExist() {
        // Arrange
        Long courseId = 1L;
        ClassRequest request = new ClassRequest("Java", courseId);

        when(courseRepository.findById(courseId))
                .thenReturn(Optional.empty());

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
        when(courseRepository.findById(courseId))
                .thenReturn(Optional.of(course));

        when(classRepository.save(any(LmsClass.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ClassRequest request = new ClassRequest(className, courseId);

        // Act
        classService.createClass(request);

        // Assert
        verify(classRepository).save(argThat(savedClass ->
                savedClass.getName().equals(className)
                        && savedClass.getCourse() == course
        ));
    }
}