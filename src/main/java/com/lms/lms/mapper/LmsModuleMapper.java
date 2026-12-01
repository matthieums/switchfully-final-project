package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsModuleResponse;
import com.lms.lms.api.dto.LmsSubmoduleResponse;
import com.lms.lms.domain.LmsModule;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LmsModuleMapper {

    LmsSubmoduleMapper lmsSubmoduleMapper;

    public LmsModuleMapper(LmsSubmoduleMapper lmsSubmoduleMapper) {
        this.lmsSubmoduleMapper = lmsSubmoduleMapper;
    }

    public LmsModuleResponse toResponse(LmsModule entity){
        return new LmsModuleResponse()
                .withId(entity.)
        );
    }

    private List<LmsSubmoduleResponse> toSubmoduleResponse() {
        return null;
    }
}
