package com.lms.lms.api.controller;

import com.lms.lms.api.dto.CodelabCreatedResponse;
import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabUpdateRequest;
import com.lms.lms.api.dto.CodelabUpdatedResponse;
import com.lms.lms.service.LmsCodelabService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/codelabs")
public class LmsCodelabController {

    private final LmsCodelabService lmsCodelabService;

    public LmsCodelabController(LmsCodelabService lmsCodelabService) {
        this.lmsCodelabService = lmsCodelabService;
    }

    @PreAuthorize("hasRole('COACH')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a LmsCodelab")
    public CodelabCreatedResponse createLmsCodelab(@RequestBody @Valid CodelabCreateRequest request) {
        return lmsCodelabService.createCodelab(request);
    }

    @PreAuthorize("hasRole('COACH')")
    @PutMapping(path = "/{id}", consumes = "application/json", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update a LmsCodelab")
    public CodelabUpdatedResponse updateLmsCodelab(@PathVariable("id") Long id, @RequestBody @Valid CodelabUpdateRequest request) {
        return lmsCodelabService.update(id, request);
    }

}
