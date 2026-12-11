package com.lms.lms.api.dto;

import java.util.List;

public record LmsTableOfContentsResponse(
        String courseName,
        ProgressCounts progressCounts,
        List<LmsTableOfContentsModulesResponse> modules
) {
}
