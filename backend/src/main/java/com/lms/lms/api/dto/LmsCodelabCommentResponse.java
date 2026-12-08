package com.lms.lms.api.dto;

import java.time.OffsetDateTime;

public record LmsCodelabCommentResponse(
        Long id,
        String comment,
        OffsetDateTime createdAt
) {
}
