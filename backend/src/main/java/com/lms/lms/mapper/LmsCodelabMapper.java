package com.lms.lms.mapper;

import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabResponse;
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

    public static CodelabResponse toResponse(LmsCodelab codelab) {
        return new CodelabResponse(
                codelab.getId(),
                codelab.getName(),
                codelab.getDescription()
        );
    }
}
