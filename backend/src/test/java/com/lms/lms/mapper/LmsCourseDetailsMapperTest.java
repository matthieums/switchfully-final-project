package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCourseDetails;
import com.lms.lms.domain.LmsCourse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.lms.lms.test_data.LmsCourseTestData.*;
import static org.assertj.core.api.Assertions.assertThat;

class LmsCourseDetailsMapperTest {

    private final LmsCourseDetailsMapper mapper = new LmsCourseDetailsMapper();

    @Test
    void mapsTheWholeTree() {
        LmsCourseDetails result = mapper.toDetails(javaCourse());

        assertThat(result).isEqualTo(new LmsCourseDetails(5L, "Java", List.of(
                new LmsCourseDetails.Module(1L, "Java basics", List.of(
                        new LmsCourseDetails.Submodule(10L, "Variables", List.of(
                                new LmsCourseDetails.Codelab(100L, "Hello World"))))))));
    }

    @Test
    void sortsEveryLevelById() {
        LmsCourse course = course(1L, "Course",
                module(3L, "M3"),
                module(1L, "M1",
                        subModule(20L, "S20", codelab(202L, "C202"), codelab(201L, "C201")),
                        subModule(10L, "S10")),
                module(2L, "M2"));

        LmsCourseDetails result = mapper.toDetails(course);

        assertThat(result.modules()).extracting(LmsCourseDetails.Module::id)
                .containsExactly(1L, 2L, 3L);
        assertThat(result.modules().getFirst().submodules()).extracting(LmsCourseDetails.Submodule::id)
                .containsExactly(10L, 20L);
        assertThat(result.modules().getFirst().submodules().get(1).codelabs())
                .extracting(LmsCourseDetails.Codelab::id)
                .containsExactly(201L, 202L);
    }

    @Test
    void emptyCollectionsBecomeEmptyLists() {
        LmsCourseDetails result = mapper.toDetails(course(1L, "Empty", module(1L, "No subs")));

        assertThat(result.modules()).hasSize(1);
        assertThat(result.modules().getFirst().submodules()).isEmpty();
    }

    @Test
    void courseWithoutModulesHasEmptyModuleList() {
        assertThat(mapper.toDetails(course(1L, "Empty")).modules()).isEmpty();
    }
}