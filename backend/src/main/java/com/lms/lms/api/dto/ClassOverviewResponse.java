package com.lms.lms.api.dto;

import java.util.List;

public record ClassOverviewResponse(
        ClassResponse classDetails,
        List<StudentResponse> students,
        List<LmsCoachResponse> coaches) {}
