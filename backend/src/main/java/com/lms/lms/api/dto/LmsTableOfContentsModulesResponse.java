package com.lms.lms.api.dto;

import java.util.List;

public record LmsTableOfContentsModulesResponse(
        Long id,
        String name,
        ProgressCounts progressCounts,
        List<LmsTableOfContentsSubModuleResponse> subModules
) {
}
