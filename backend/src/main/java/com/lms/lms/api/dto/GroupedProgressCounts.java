package com.lms.lms.api.dto;

public record GroupedProgressCounts(
        Long id,
        Long totalCodelabs,
        Long completedCodelabs
) {}
