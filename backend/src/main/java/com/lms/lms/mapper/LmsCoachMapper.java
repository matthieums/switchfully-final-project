package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCoachResponse;
import com.lms.lms.domain.LmsCoach;

import java.util.List;

public class LmsCoachMapper {
    public static LmsCoachResponse toDto(LmsCoach entity) {
        return new LmsCoachResponse(
                entity.getId()
        );
    }
    public static List<LmsCoachResponse> toDto(List<LmsCoach> entities) {
        return entities.stream()
                .map(LmsCoachMapper::toDto)
                .toList();
    }
}
