package com.lms.lms.api.dto;

public record LmsSubModuleResponse(
        Long subModuleId,
        Long ModuleId,
        String name
) {
}
