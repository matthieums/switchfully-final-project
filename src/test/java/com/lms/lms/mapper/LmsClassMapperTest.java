package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassCreatedResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCourse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LmsClassMapperTest {

    @Test
    void shouldMapClassToDto() {
        // Arrange
        LmsCourse course = new LmsCourse();
        LmsClass lmsClass = new LmsClass("Java", course);

        // Act
        ClassCreatedResponse response = LmsClassMapper.toResponse(lmsClass);

        // Assert
        assertThat(response.getName()).isEqualTo("Java");
        assertThat(response.getCourseId()).isEqualTo(course.getId());
    }

    @Test
    void shouldReturnNullCourseIdWhenClassHasNoCourse() {
        // Arrange
        LmsClass lmsClass = new LmsClass("Java", null);

        // Act
        ClassCreatedResponse response = LmsClassMapper.toResponse(lmsClass);

        // Assert
        assertThat(response.getName()).isEqualTo("Java");
        assertThat(response.getCourseId()).isNull();
    }
}