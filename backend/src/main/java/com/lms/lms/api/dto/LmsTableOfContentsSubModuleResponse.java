package com.lms.lms.api.dto;

public record LmsTableOfContentsSubModuleResponse(
        Long id,
        String name,
        ProgressCounts progressCounts
) {
}
