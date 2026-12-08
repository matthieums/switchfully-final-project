package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsCodelabCommentCreateRequest;
import com.lms.lms.api.dto.LmsCodelabCommentResponse;
import com.lms.lms.service.LmsCodelabCommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public LmsCodelabCommentResponse createComment(@PathVariable long codelabId,
                                                   @Valid
                                                          @RequestBody LmsCodelabCommentCreateRequest request) {
        return lmsCodelabCommentService.createComment(request, codelabId);
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public List<LmsCodelabCommentResponse> getComments(@PathVariable long codelabId) {
    return lmsCodelabCommentService.getComments(codelabId);
    }
}
