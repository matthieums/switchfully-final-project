package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassOverviewResponse;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsStudent;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LmsClassMapper {

    public static ClassResponse toResponse(LmsClass lmsClass) {
        return new ClassResponse()
                .withId(lmsClass.getId())
                .withName(lmsClass.getName())
                .withCourseId(lmsClass.getCourseId());
    }

    public static List<ClassResponse> toResponse(List<LmsClass> lmsClasses) {
        return lmsClasses.stream()
                .map(LmsClassMapper::toResponse)
                .toList();
    }

    public static ClassOverviewResponse toOverviewResponse(
            LmsClass lmsClass,
            List<LmsStudent> students,
            List<LmsCoach> coaches
    ) {
        return new ClassOverviewResponse(
                lmsClass.getId(),
                lmsClass.getName(),
                lmsClass.getCourse() == null ? null : lmsClass.getCourse().getId(),
                StudentMapper.toClassMember(students),
                LmsCoachMapper.toClassMember(coaches)
        );
    }


}
