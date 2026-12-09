package com.lms.lms.api.dto;

public record LmsSubModuleResponse(
        Long subModuleId,
        Long moduleId,
        String name
) {
}
