package com.lms.lms.mapper;

import com.lms.lms.api.dto.LmsCreateSubModuleRequest;
import com.lms.lms.api.dto.LmsSubModuleResponse;
import com.lms.lms.api.dto.LmsSubModuleSummaryResponse;
import com.lms.lms.api.dto.*;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.domain.LmsSubModule;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;


@Component
public class LmsSubModuleMapper {

    public LmsSubModuleMapper() {

    }

    public static LmsSubModule toEntity(LmsCreateSubModuleRequest request) {
        LmsSubModule subModule = new LmsSubModule();
        subModule.setName(request.name());

        return subModule;
    }

    public static LmsSubModuleResponse toResponse(LmsSubModule subModule, long moduleId) {
        return new LmsSubModuleResponse(
                subModule.getId(),
                moduleId,
                subModule.getName()
        );
    }

    public static LmsSubModuleSummaryResponse toSummaryResponse(LmsSubModule subModule) {
        return new LmsSubModuleSummaryResponse(
           subModule.getId(),
                subModule.getName()
        );
    }
          
    public static OverviewLmsSubModuleResponse toOverviewResponse(LmsSubModule subModule){
        return new OverviewLmsSubModuleResponse(
                subModule.getId(),
                subModule.getName()
        );
    }

    public static UpdatedLmsSubModuleResponse toUpdateResponse(String oldName, String newName){
        return new UpdatedLmsSubModuleResponse(
                oldName,
                newName
        );
    }

    public static ListOverviewLmsSubModulesResponse toListOverviewResponse(List<LmsSubModule> subModules){
        return new ListOverviewLmsSubModulesResponse(
                subModules.stream()
                        .map(LmsSubModuleMapper::toOverviewResponse)
                        .toList()
        );
    }

    public static LmsSubModuleIncludeCodelabsResponse toSubModuleIncludeCodelabsResponse(LmsSubModule lmsSubModule){
        return new LmsSubModuleIncludeCodelabsResponse(
                lmsSubModule.getId(),
                lmsSubModule.getName(),
                toCodelabResponseList(lmsSubModule.getCodelabs())
        );
    }

    private static List<CodelabResponse> toCodelabResponseList(Set<LmsCodelab> codelabs){
        return codelabs.stream()
                .map(LmsCodelabMapper::toResponse)
                .toList();
    }



}
