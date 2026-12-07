package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsCodelabCommentCreateRequest;
import com.lms.lms.api.dto.LmsCodelabCommentCreatedResponse;
import com.lms.lms.api.dto.LmsModuleCreateRequest;
import com.lms.lms.api.dto.LmsModuleResponse;
import com.lms.lms.service.LmsCodelabCommentService;
import com.lms.lms.service.LmsModuleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/codelabs/{codelabId}/comments")
public class LmsCodelabCommentController {
    public static final String RESOURCE_NAME = "modules";
    private final LmsCodelabCommentService lmsCodelabCommentService;



    public LmsCodelabCommentController(LmsCodelabCommentService lmsCodelabCommentService) {
        this.lmsCodelabCommentService = lmsCodelabCommentService;
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LmsCodelabCommentCreatedResponse createComment(@PathVariable long codelabId,
                                                          @Valid
                                          @RequestBody LmsCodelabCommentCreateRequest request) {
        return lmsCodelabCommentService.createComment(codelabId, request);
    }
