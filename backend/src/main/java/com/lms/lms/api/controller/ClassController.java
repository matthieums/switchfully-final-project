package com.lms.lms.api.controller;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassCreatedResponse;
import com.lms.lms.service.LmsClassService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/" + ClassController.RESOURCE_NAME)
public class ClassController {
    public static final String RESOURCE_NAME = "class";
    private final LmsClassService lmsClassService;

    public ClassController(LmsClassService lmsClassService) {
        this.lmsClassService = lmsClassService;
    }

    @PreAuthorize("hasRole('COACH')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ClassCreatedResponse createClass(@Valid @RequestBody ClassCreateRequest dto) {
        return lmsClassService.createClass(dto);
    }
}
