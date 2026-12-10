package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassMemberResponse;
import com.lms.lms.api.dto.LmsCoachDetails;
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

    public static LmsCoachDetails toDetails(LmsCoach coach) {
        return new LmsCoachDetails(
                coach.getId(),
                coach.getLmsUsers().getFirstname(),
                coach.getLmsUsers().getLastname(),
                coach.getLmsUsers().getDisplayName(),
                coach.getLmsUsers().getEmail(),
                coach.getLmsClasses() == null ? List.of() :
                        coach.getLmsClasses()
                                .stream()
                                .map(LmsClassMapper::toResponse)
                                .toList()
        );
    }

    public static ClassMemberResponse toClassMember(LmsCoach coach) {
        return new ClassMemberResponse(
                coach.getId(),
                coach.getLmsUsers().getDisplayName()
        );
    }

    public static List<ClassMemberResponse> toClassMember(List<LmsCoach> coaches) {
        return coaches.stream()
                .map(LmsCoachMapper::toClassMember)
                .toList();
    }

}
