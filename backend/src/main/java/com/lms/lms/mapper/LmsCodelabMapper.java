package com.lms.lms.mapper;

import com.lms.lms.api.dto.*;
import com.lms.lms.domain.LmsCodelab;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class LmsCodelabMapper {

    public LmsCodelab toEntity(CodelabCreateRequest request) {
        return new LmsCodelab(
                request.name(),
                request.description()
        );
    }

    public CodelabCreatedResponse toCreatedResponse(LmsCodelab codelab) {
        return new CodelabCreatedResponse(
                codelab.getId(),
                codelab.getName(),
                codelab.getDescription()
        );
    }

    public CodelabUpdatedResponse toUpdatedResponse(LmsCodelab codelab) {
        Set<LmsSubModuleSummaryResponse> subModuleDtos = codelab.getSubModules().stream()
                .map(LmsSubModuleMapper::toSummaryResponse)
                .collect(Collectors.toSet());

        return new CodelabUpdatedResponse(
                codelab.getId(),
                codelab.getName(),
                codelab.getDescription(),
                subModuleDtos
        );
    }

    public static CodelabResponse toResponse(LmsCodelab codelab) {
        return new CodelabResponse(
                codelab.getId(),
                codelab.getName()
        );
    }

    public CodelabDetailResponse toDetailResponse(LmsCodelab codelab) {
        Set<LmsSubModuleSummaryResponse> subModuleDtos = codelab.getSubModules().stream()
                .map(LmsSubModuleMapper::toSummaryResponse)
                .collect(Collectors.toSet());

        return new CodelabDetailResponse(
                codelab.getId(),
                codelab.getName(),
                codelab.getDescription(),
                subModuleDtos
        );
    }
}


