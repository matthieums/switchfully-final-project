package com.lms.lms.api.controller;

import com.lms.lms.api.dto.*;
import com.lms.lms.service.LmsCodelabService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/codelabs")
public class LmsCodelabController {

    private static final Logger logger = LoggerFactory.getLogger(LmsCodelabController.class);

    private final LmsCodelabService lmsCodelabService;

    public LmsCodelabController(LmsCodelabService lmsCodelabService) {
        this.lmsCodelabService = lmsCodelabService;
    }

    @PreAuthorize("hasAnyRole('STUDENT', 'COACH')")
    @GetMapping("/{codelabId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get codelab details")
    public CodelabDetailResponse getLmsCodelab(@PathVariable long codelabId) {
        logger.info("GET /codelabs endpoint hit with payload: {}", codelabId);
        return lmsCodelabService.getCodelab(codelabId);
    }

    @PreAuthorize("hasRole('COACH')")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get codelab details")
    public List<CodelabDetailResponse> getAllLmsCodelabs() {
        logger.info("GET /codelabs endpoint hit with payload: {}");
        return lmsCodelabService.getAllCodelabs();
    }

    @PreAuthorize("hasRole('COACH')")
    @GetMapping()
    @ResponseStatus(HttpStatus.OK)
    public List<CodelabResponse> getAllCodelabs() {
        return lmsCodelabService.getAllCodelabs();
    }


    @PreAuthorize("hasRole('COACH')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a LmsCodelab")
    public CodelabCreatedResponse createLmsCodelab(@RequestBody @Valid CodelabCreateRequest request) {
        logger.info("POST /codelabs endpoint hit with payload: {}", request);
        return lmsCodelabService.createCodelab(request);
    }

    @PreAuthorize("hasRole('COACH')")
    @PutMapping(path = "/{id}", consumes = "application/json", produces = "application/json")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update a LmsCodelab")
    public CodelabDetailResponse updateLmsCodelab(@PathVariable("id") Long id, @RequestBody @Valid CodelabUpdateRequest request) {
        logger.info("PUT /codelabs/{} endpoint hit with payload: {}", id, request);
        return lmsCodelabService.update(id, request);
    }

}
