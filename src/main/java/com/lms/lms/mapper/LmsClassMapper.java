package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassCreatedResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;

public class LmsClassMapper {
    public static ClassCreatedResponse toResponse(LmsClass lmsClass) {

//        For the reviewer: I changed the class name to ClassCREATEDResponse because
//        This will be the response to the CREATION of a class
//        -> It contains ONE coach
//        In the future, we might need other types of DTO containing
//        The entire list of coaches,since classes could belong to multiple coaches.
        return new ClassCreatedResponse()
                .withId(lmsClass.getId())
                .withName(lmsClass.getName())
                .withCourseId(lmsClass.getCourseId())
                .withCoachId(lmsClass.getPrimaryCoach().getId());
    }
}
