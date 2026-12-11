package com.lms.lms.mapper;

import com.lms.lms.api.dto.*;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsSubModule;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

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

    public static LmsTableOfContentsResponse toResponseTableOfContents(
            LmsCourse course,
            ProgressCounts progressCounts,
            Map<Long, ProgressCounts> moduleProgress,
            Map<Long, ProgressCounts> subModuleProgress
    ) {
        return new LmsTableOfContentsResponse(
                course.getName(),
                progressCounts,
                course.getModules().stream()
                        .map(module -> toResponseTableOfContentsModules(
                                module,
                                moduleProgress.get(module.getId()),
                                subModuleProgress
                        ))
                        .toList()
        );
    }

    public static LmsTableOfContentsModulesResponse toResponseTableOfContentsModules(LmsModule module, ProgressCounts progressCounts, Map<Long, ProgressCounts> subModuleProgress) {

        return new LmsTableOfContentsModulesResponse(
                module.getId(),
                module.getName(),
                progressCounts,
                module.getSubModules().stream()
                        .map(subModule -> toResponseTableOfContentsSubModules(
                                subModule,
                                subModuleProgress.get(subModule.getId())
                        ))
                        .toList()
        );


    }

    public static LmsTableOfContentsSubModuleResponse toResponseTableOfContentsSubModules(LmsSubModule subModule, ProgressCounts progressCounts) {
        return new LmsTableOfContentsSubModuleResponse(
                subModule.getId(),
                subModule.getName(),
                progressCounts
        );

    }

}
