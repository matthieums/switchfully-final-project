package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassCreatedResponse;
import com.lms.lms.domain.LmsClass;
import org.springframework.stereotype.Component;

@Component
public class LmsClassMapper {
    public static ClassCreatedResponse toResponse(LmsClass lmsClass) {
        return new ClassCreatedResponse()
                .withId(lmsClass.getId())
                .withName(lmsClass.getName())
                .withCourseId(lmsClass.getCourseId());
    }
}
