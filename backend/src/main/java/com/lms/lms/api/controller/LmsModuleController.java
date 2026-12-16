package com.lms.lms.api.controller;

import com.lms.lms.api.dto.*;
import com.lms.lms.mapper.LmsModuleMapper;
import com.lms.lms.service.LmsModuleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class LmsModuleController {
    public static final String RESOURCE_NAME = "modules";
    private final LmsModuleService lmsModuleService;
    private final LmsModuleMapper lmsModuleMapper;

    public LmsModuleController(LmsModuleService lmsModuleService, LmsModuleMapper lmsModuleMapper) {
        this.lmsModuleService = lmsModuleService;
        this.lmsModuleMapper = lmsModuleMapper;
    }

    @PreAuthorize("hasRole('COACH')")
    @PostMapping(path = "/courses/{courseId}/" + RESOURCE_NAME,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LmsModuleResponse createModule(@PathVariable long courseId,
                                          @Valid
                                          @RequestBody LmsModuleCreateRequest request) {
        return lmsModuleService.createModule(courseId, request);
    }

    @PreAuthorize("hasRole('COACH')")
    @PutMapping(RESOURCE_NAME + "/{moduleId}/submodules/{submoduleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addSubModule(@PathVariable Long moduleId, @PathVariable Long submoduleId) {
        lmsModuleService.addModule(moduleId, submoduleId);
    }

    @PreAuthorize("hasRole('COACH')")
    @DeleteMapping(RESOURCE_NAME + "/{moduleId}/submodules/{submoduleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeSubModule(@PathVariable Long moduleId, @PathVariable Long submoduleId){
        lmsModuleService.removeSubModule(moduleId, submoduleId);
    }

    @PreAuthorize("hasRole('COACH')")
    @PostMapping(path = RESOURCE_NAME,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LmsModuleResponse createModule(@Valid
                                          @RequestBody LmsModuleCreateRequest request) {
        return lmsModuleService.createModule(request);
    }

    @PreAuthorize("hasRole('COACH')")
    @GetMapping(path = RESOURCE_NAME + "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public LmsModuleResponse getModule(@PathVariable Long id) {
        return lmsModuleMapper.toResponseIncludeSubModules(lmsModuleService.findById(id));
    }

    @PreAuthorize("hasRole('COACH')")
    @GetMapping(path = RESOURCE_NAME, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public List<LmsModuleResponse> getAll() {
        return lmsModuleMapper.moduleListToResponse(lmsModuleService.getAll());
    }

    @PreAuthorize("hasRole('COACH')")
    @PutMapping(path = RESOURCE_NAME + "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public LmsModuleResponse updateModule(@PathVariable Long id,
                                                 @Valid @RequestBody LmsModuleUpdateRequest request) {
        return lmsModuleMapper.toResponse(lmsModuleService.update(id, request));
    }

}
