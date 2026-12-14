package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCourseDetails;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsSubModule;
import org.springframework.stereotype.Component;

import java.util.Comparator;

@Component
public class LmsCourseDetailsMapper {

    public LmsCourseDetails toDetails(LmsCourse course) {
        return new LmsCourseDetails(
                course.getId(),
                course.getName(),
                course.getModules().stream()
                        .sorted(Comparator.comparing(LmsModule::getId))
                        .map(this::toModule)
                        .toList()
        );
    }

    private LmsCourseDetails.Module toModule(LmsModule module) {
        return new LmsCourseDetails.Module(
                module.getId(),
                module.getName(),
                module.getSubModules().stream()
                        .sorted(Comparator.comparing(LmsSubModule::getId))
                        .map(this::toSubmodule)
                        .toList()
        );
    }

    private LmsCourseDetails.Submodule toSubmodule(LmsSubModule subModule) {
        return new LmsCourseDetails.Submodule(
                subModule.getId(),
                subModule.getName(),
                subModule.getCodelabs().stream()
                        .sorted(Comparator.comparing(LmsCodelab::getId))
                        .map(this::toCodelab)
                        .toList()
        );
    }

    private LmsCourseDetails.Codelab toCodelab(LmsCodelab codelab) {
        return new LmsCourseDetails.Codelab(codelab.getId(), codelab.getName());
    }
}
