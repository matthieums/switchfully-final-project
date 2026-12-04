package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCourseCreatedResponse;
import com.lms.lms.domain.LmsCourse;
import org.springframework.stereotype.Component;

@Component
public class LmsCourseMapper {
    public LmsCourseCreatedResponse toResponse(LmsCourse course) {
        return new LmsCourseCreatedResponse(
                course.getId(),
                course.getName(),
                course.getModules()
        );
    }
}
