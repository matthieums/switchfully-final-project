package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.domain.LmsClass;

public class LmsClassMapper {
    public static ClassResponse toResponse(LmsClass lmsClass) {

        return new ClassResponse()
                .withId(lmsClass.getId())
                .withName(lmsClass.getName())
                .withCourseId(lmsClass.getCourseId());
    }
}
