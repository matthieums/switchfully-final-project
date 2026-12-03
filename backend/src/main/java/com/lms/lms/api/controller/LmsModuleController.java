package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsCreateSubModuleRequest;
import com.lms.lms.api.dto.LmsSubModuleResponse;
import com.lms.lms.service.LmsModuleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("modules")
public class LmsModuleController {

    private final LmsModuleService lmsModuleService;


    public LmsModuleController(LmsModuleService lmsModuleService) {
        this.lmsModuleService = lmsModuleService;
    }

    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(
            path = "/{moduleId}/submodules",
            consumes = "application/json")
    public LmsSubModuleResponse createSubModule(
            @PathVariable long moduleId,
            @Valid
            @RequestBody LmsCreateSubModuleRequest lmsCreateSubModuleRequest) {

        return lmsModuleService.createSubModule(moduleId, lmsCreateSubModuleRequest);

    }

}
