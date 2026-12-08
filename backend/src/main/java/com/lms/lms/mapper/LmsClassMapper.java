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

    public static ClassOverviewResponse toOverviewResponse(
            LmsClass LmsClass,
            List<LmsStudent> students,
            List<LmsCoach> coaches
    ) {
        return new ClassOverviewResponse(
                LmsClassMapper.toResponse(LmsClass),
                StudentMapper.mapToStudentResponse(students),
                LmsCoachMapper.toDto(coaches)
        );
    }


}
