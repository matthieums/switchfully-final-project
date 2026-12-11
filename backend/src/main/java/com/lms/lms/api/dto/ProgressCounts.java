package com.lms.lms.api.dto;

public record ProgressCounts(
        long completedCodelabs,
        long totalCodelabs
) {
}
