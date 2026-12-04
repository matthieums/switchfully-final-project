package com.lms.lms.api.dto;

import com.lms.lms.domain.LmsModule;
import java.util.Set;

public record LmsCourseCreatedResponse (
        Long id,
        String name,
        Set<LmsModule> modules
){}
