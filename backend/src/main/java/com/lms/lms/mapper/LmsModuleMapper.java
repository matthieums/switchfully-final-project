package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsModuleCreateRequest;
import com.lms.lms.api.dto.LmsModuleResponse;
import com.lms.lms.api.dto.LmsSubModuleResponse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsSubModule;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class LmsModuleMapper {

    LmsSubModuleMapper lmsSubModuleMapper;

    public LmsModuleMapper(LmsSubModuleMapper lmsSubModuleMapper) {
        this.lmsSubModuleMapper = lmsSubModuleMapper;
    }

    public LmsModuleResponse toResponse(LmsModule entity){
        return new LmsModuleResponse()
                .withId(entity.getId())
                .withName(entity.getName());
    }

    public LmsModuleResponse toResponseIncludeSubModules(LmsModule entity){
        return new LmsModuleResponse()
                .withId(entity.getId())
                .withName(entity.getName())
                .withSubmoduleResponseList(toSubmoduleResponse(entity.getSubModules(), entity.getId()));
    }

    private List<LmsSubModuleResponse> toSubmoduleResponse(Set<LmsSubModule> subModules, Long moduleId) {
        return subModules.stream()
                .map(subModule -> LmsSubModuleMapper.toResponse(subModule, moduleId))
                .toList();
    }

    public LmsModule toEntity(LmsModuleCreateRequest request) {
        return new LmsModule(request.name());
    }

    public List<LmsModuleResponse> moduleListToResponse(Set<LmsModule> modules) {
        return modules.stream()
                .map(this::toResponse)
                .toList();
    }
}
