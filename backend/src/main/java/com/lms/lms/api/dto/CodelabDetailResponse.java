package com.lms.lms.api.dto;

import java.util.Set;

public record CodelabDetailResponse(
        Long id,
        String name,
        String description,
        Set<LmsSubModuleSummaryResponse> subModules
) {
}
