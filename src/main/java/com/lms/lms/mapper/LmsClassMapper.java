package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCourse;

import java.util.Optional;

public class LmsClassMapper {
    public static ClassResponse toDto(LmsClass lmsClass) {

        // If we allow classes to exist without being associated to a course, we need this check
        Long courseId = Optional.ofNullable(lmsClass.getCourse())
                .map(LmsCourse::getId)
                .orElse(null);

        return new ClassResponse()
                .withId(lmsClass.getId())
                .withName(lmsClass.getName())
                .withCourseId(courseId);
    }
}
