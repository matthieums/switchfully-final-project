package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCourseResponse;
import com.lms.lms.api.dto.LmsCourseIncludeModulesResponse;
import com.lms.lms.domain.LmsCourse;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class LmsCourseMapper {
    private final LmsModuleMapper lmsModuleMapper;

    public LmsCourseMapper(LmsModuleMapper lmsModuleMapper) {
        this.lmsModuleMapper = lmsModuleMapper;
    }

    public static LmsCourseResponse toResponse(LmsCourse course) {
        return new LmsCourseResponse(
                course.getId(),
                course.getName()
        );
    }

        public List<LmsCourseResponse> toResponse(List<LmsCourse> courses) {
            return courses.stream()
                    .map(LmsCourseMapper::toResponse)
                    .toList();
    }

    public LmsCourseIncludeModulesResponse toResponseIncludeModules(LmsCourse course) {
        return new LmsCourseIncludeModulesResponse(course.getName(), lmsModuleMapper.moduleListToResponse(course.getModules()));
    }
}
