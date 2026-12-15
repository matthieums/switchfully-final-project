package com.lms.lms.api.controller;

import com.lms.lms.api.dto.*;
import com.lms.lms.service.LmsSubModuleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import com.lms.lms.api.dto.LmsCreateSubModuleRequest;
import com.lms.lms.api.dto.LmsSubModuleResponse;
import com.lms.lms.service.LmsModuleService;
import org.springframework.web.bind.annotation.*;

@RestController
public class LmsSubModuleController {
    public static final String RESOURCE_NAME = "submodules";

    private final LmsSubModuleService lmsSubModuleService;
    private final LmsModuleService lmsModuleService;

    public LmsSubModuleController(LmsSubModuleService lmsSubModuleService, LmsModuleService lmsModuleService) {
        this.lmsModuleService = lmsModuleService;
        this.lmsSubModuleService = lmsSubModuleService;
    }

    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(
            path = "/modules/{moduleId}/" + RESOURCE_NAME,
            consumes = "application/json")
    public LmsSubModuleResponse createSubModule(
            @PathVariable long moduleId,
            @Valid
            @RequestBody LmsCreateSubModuleRequest lmsCreateSubModuleRequest) {
        return lmsModuleService.createSubModule(moduleId, lmsCreateSubModuleRequest);

    }

    @PreAuthorize("hasRole('COACH')")
    @PutMapping(RESOURCE_NAME + "/{submoduleId}/codelabs/{codelabId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addSubModule(@PathVariable Long submoduleId, @PathVariable Long codelabId) {
        lmsSubModuleService.addCodelab(submoduleId, codelabId);
    }

    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(
            path = RESOURCE_NAME,
            consumes = "application/json")
    public LmsSubModuleSummaryResponse createSubModule(
            @Valid
            @RequestBody LmsCreateSubModuleRequest lmsCreateSubModuleRequest) {
        return lmsModuleService.createSubModule(lmsCreateSubModuleRequest);

    }


    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.OK)
    @PutMapping("/submodules/{subModuleId}")
    public UpdatedLmsSubModuleResponse updateSubmodule(
            @PathVariable long subModuleId,
            @Valid @RequestBody UpdateLmsSubModuleRequest request
    ){
        return lmsSubModuleService.updateSubModule(subModuleId, request);
    }

    @PreAuthorize("hasRole('COACH')")
    @DeleteMapping(RESOURCE_NAME + "/{submoduleId}/codelabs/{codelabId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeCodelab(@PathVariable Long submoduleId, @PathVariable Long codelabId){
        lmsSubModuleService.removeSubModule(submoduleId, codelabId);
    }

    @PreAuthorize("hasRole('STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/modules/{moduleId}/submodules")
    public ListOverviewLmsSubModulesResponse getOverviewLmsSubModules(
            @PathVariable long moduleId
    ){

        return lmsSubModuleService.getOverviewLmsSubModules(moduleId);

    }

    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping(RESOURCE_NAME + "/{submoduleId}")
    public LmsSubModuleIncludeCodelabsResponse getIncludeCodelabs(
            @PathVariable long submoduleId
    ){

        return lmsSubModuleService.getLmsSubModulesIncludeCodelabs(submoduleId);

    }

    @PreAuthorize("hasAnyRole('STUDENT', 'COACH')")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/submodules")
    public ListOverviewLmsSubModulesResponse getAllLmsSubModules(){
        return lmsSubModuleService.getAllLmsSubModules();
    }





}
