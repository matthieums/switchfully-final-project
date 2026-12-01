package com.lms.lms.api.controller;

import com.lms.lms.api.dto.ClassRequest;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.service.LmsClassService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

@RestController
@RequestMapping("/" + CoachController.RESOURCE_NAME)
public class CoachController {
    public static final String RESOURCE_NAME = "coach";
    private final LmsClassService lmsClassService;

    public CoachController(LmsClassService lmsClassService) {
        this.lmsClassService = lmsClassService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ClassResponse createClass(@Valid @RequestBody ClassRequest dto) {
        return lmsClassService.createClass(dto);
    }
}
