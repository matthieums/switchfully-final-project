package com.lms.lms.api.controller;


import com.lms.lms.api.dto.LmsModuleCreateRequest;
import com.lms.lms.api.dto.LmsModuleResponse;
import com.lms.lms.service.LmsModuleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class LmsModuleController {
    public static final String RESOURCE_NAME = "modules";
    private final LmsModuleService lmsModuleService;

    public LmsModuleController(LmsModuleService lmsModuleService) {
        this.lmsModuleService = lmsModuleService;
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

}
