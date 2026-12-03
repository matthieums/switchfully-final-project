package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassCreatedResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LmsClassMapperTest {
    private LmsCoach coach;

    @BeforeEach
    void setup() {
        coach = new LmsCoach();
    }

    @Test
    void shouldMapClassToDto() {
        // Arrange
        LmsCourse course = new LmsCourse();
        LmsClass lmsClass = new LmsClass("Java", course);
        lmsClass.addCoach(coach);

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
        lmsClass.addCoach(coach);

        // Act
        ClassCreatedResponse response = LmsClassMapper.toResponse(lmsClass);

        // Assert
        assertThat(response.getName()).isEqualTo("Java");
        assertThat(response.getCourseId()).isNull();
    }
}