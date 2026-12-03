package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCreateSubModuleRequest;
import com.lms.lms.api.dto.LmsSubModuleResponse;
import com.lms.lms.domain.LmsSubModule;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LmsSubModuleMapperTest {

    @Test
    void toEntity_mapsNameAndLeavesIdForDatabase() {
        LmsCreateSubModuleRequest request = new LmsCreateSubModuleRequest("Inheritance");

        LmsSubModule subModule = LmsSubModuleMapper.toEntity(request);

        assertEquals("Inheritance", subModule.getName());
        assertNull(subModule.getId());
    }

    @Test
    void toResponse_mapsSubModuleIdParentModuleIdAndName() {
        LmsSubModule subModule = new LmsSubModule();
        subModule.setId(12L);
        subModule.setName("Inheritance");

        LmsSubModuleResponse response = LmsSubModuleMapper.toResponse(subModule, 5L);

        assertEquals(12L, response.subModuleId().longValue());
        assertEquals(5L, response.ModuleId().longValue());
        assertEquals("Inheritance", response.name());
    }
}
