package com.lms.lms.api.dto;

import java.util.Set;

public record CodelabUpdatedResponse(
        Long id,
        String name,
        String description,
        Set<LmsSubModuleSummaryResponse> subModules
) {
}
