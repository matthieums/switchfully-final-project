package com.lms.lms.mapper;

import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabCreatedResponse;
import com.lms.lms.domain.LmsCodelab;
import org.springframework.stereotype.Component;

@Component
public class LmsCodelabMapper {

    public LmsCodelab toEntity(CodelabCreateRequest request) {
        return new LmsCodelab(
                request.name(),
                request.description()
        );
    }

    public static CodelabCreatedResponse toResponse(LmsCodelab codelab) {
        return new CodelabCreatedResponse(
                codelab.getId(),
                codelab.getName(),
                codelab.getDescription()
        );
    }
}
