package com.lms.lms.api.dto;

import java.util.List;

public record LmsCourseIncludeModulesResponse(
        String name,
        List<LmsModuleResponse> modules
) {
    public boolean mode() {
        return false;
    }
}
