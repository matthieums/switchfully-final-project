package com.lms.lms.api.dto;

import java.util.List;

public record LmsSubModuleIncludeCodelabsResponse(
        Long subModuleId,
        String name,
        List<CodelabResponse> codelabs
) {
}
