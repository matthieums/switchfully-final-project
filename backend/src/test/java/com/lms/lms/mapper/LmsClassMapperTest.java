package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassMemberResponse;
import com.lms.lms.api.dto.ClassOverviewResponse;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.tuple;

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
        ClassResponse response = LmsClassMapper.toResponse(lmsClass);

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
        ClassResponse response = LmsClassMapper.toResponse(lmsClass);

        // Assert
        assertThat(response.getName()).isEqualTo("Java");
        assertThat(response.getCourseId()).isNull();
    }

    private LmsStudent student(Long id, String firstname, String lastname, String displayName) {
        LmsStudent s = new LmsStudent(new LmsUser(
                "kc-" + id, firstname, lastname, displayName, "s" + id + "@lms.com"));
        s.setId(id);
        return s;
    }

    private LmsCoach coachWithId(Long id) {
        LmsUser user = new LmsUser("kc-coach-" + id, "Co", "Ach", "coach", "coach" + id + "@lms.com");
        user.setId(id);
        LmsCoach c = new LmsCoach.CoachBuilder().withUser(user).build();
        c.setId(id);
        return c;
    }

    @Test
    void overview_containsTheClassFields() {
        LmsClass lmsClass = new LmsClass("Java", null);

        ClassOverviewResponse response =
                LmsClassMapper.toOverviewResponse(lmsClass, List.of(), List.of());

        assertThat(response.name()).isEqualTo("Java");
        assertThat(response.courseId()).isNull();
    }

    @Test
    void overview_mapsAllStudents() {
        LmsClass lmsClass = new LmsClass("Java", null);
        List<LmsStudent> students = List.of(
                student(1L, "Ann", "Lee", "Annie"),
                student(2L, "Bob", "Ray", "Bobby"));

        ClassOverviewResponse response =
                LmsClassMapper.toOverviewResponse(lmsClass, students, List.of());

        assertThat(response.students())
                .extracting(ClassMemberResponse::id, ClassMemberResponse::displayName)
                .containsExactly(tuple(1L, "Annie"), tuple(2L, "Bobby"));
    }

    @Test
    void overview_mapsAllCoaches() {
        LmsClass lmsClass = new LmsClass("Java", null);

        ClassOverviewResponse response = LmsClassMapper.toOverviewResponse(
                lmsClass, List.of(), List.of(coachWithId(10L), coachWithId(11L)));

        assertThat(response.coaches()).hasSize(2);
    }

    @Test
    void overview_withNoMembersHasEmptyListsNotNull() {
        LmsClass lmsClass = new LmsClass("Java", null);

        ClassOverviewResponse response =
                LmsClassMapper.toOverviewResponse(lmsClass, List.of(), List.of());

        assertThat(response.students()).isNotNull().isEmpty();
        assertThat(response.coaches()).isNotNull().isEmpty();
    }

    @Test
    void overview_keepsCourseIdFromTheClass() {
        LmsCourse course = new LmsCourse();
        LmsClass lmsClass = new LmsClass("Java", course);

        ClassOverviewResponse response =
                LmsClassMapper.toOverviewResponse(lmsClass, List.of(), List.of());

        assertThat(response.courseId()).isEqualTo(course.getId());
    }
}