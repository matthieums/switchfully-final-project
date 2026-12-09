package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCourseIncludeModulesResponse;
import com.lms.lms.api.dto.LmsModuleResponse;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsModule;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LmsCourseMapperTest {
    private final LmsSubModuleMapper lmsSubModuleMapper = new LmsSubModuleMapper();
    private final LmsModuleMapper lmsModuleMapper = new LmsModuleMapper(lmsSubModuleMapper);
    private final LmsCourseMapper lmsCourseMapper = new LmsCourseMapper(lmsModuleMapper);

    @Test
    void shouldMapCourseIntoResponseIncludeModules(){
        LmsModule lmsModule1 = new LmsModule("Module 1");
        LmsModule lmsModule2 = new LmsModule("Module 2");
        LmsCourse lmsCourse = new LmsCourse("Course");
        lmsCourse.addModule(lmsModule1);
        lmsCourse.addModule(lmsModule2);

        LmsCourseIncludeModulesResponse response = lmsCourseMapper.toResponseIncludeModules(lmsCourse);

        assertThat(response.name()).isEqualTo("Course");
        assertThat(response.modules())
                .hasSize(2)
                .extracting(LmsModuleResponse::getName)
                .contains("Module 1", "Module 2");
    }

    @Test
    void shouldMapCourseWithoutModulesToEmptyList() {
        LmsCourse lmsCourse = new LmsCourse("Empty course");

        LmsCourseIncludeModulesResponse response = lmsCourseMapper.toResponseIncludeModules(lmsCourse);

        assertThat(response.name()).isEqualTo("Empty course");
        assertThat(response.modules()).isNotNull().isEmpty();
    }
}
