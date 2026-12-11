package com.lms.lms.api.dto;

import java.util.List;

public record ClassOverviewResponse(
        Long id,
        String name,
        Long courseId,
        List<ClassMemberResponse> students,
        List<ClassMemberResponse> coaches) {}
