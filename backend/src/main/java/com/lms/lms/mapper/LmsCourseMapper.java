package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCourseCreatedResponse;
import com.lms.lms.api.dto.LmsCourseIncludeModulesResponse;
import com.lms.lms.domain.LmsCourse;
import org.springframework.stereotype.Component;

@Component
public class LmsCourseMapper {
    private final LmsModuleMapper lmsModuleMapper;

    public LmsCourseMapper(LmsModuleMapper lmsModuleMapper) {
        this.lmsModuleMapper = lmsModuleMapper;
    }

    public LmsCourseCreatedResponse toResponse(LmsCourse course) {
        return new LmsCourseCreatedResponse(
                course.getId(),
                course.getName()
        );
    }

    public LmsCourseIncludeModulesResponse toResponseIncludeModules(LmsCourse course) {
        return new LmsCourseIncludeModulesResponse(course.getName(), lmsModuleMapper.moduleListToResponse(course.getModules()));
    }
}
