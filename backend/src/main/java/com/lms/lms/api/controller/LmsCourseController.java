package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsCourseCreatedResponse;
import com.lms.lms.api.dto.LmsCourseCreateRequest;
import com.lms.lms.mapper.LmsCourseMapper;
import com.lms.lms.service.LmsCourseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/courses")
public class LmsCourseController {

    private final LmsCourseService lmsCourseService;
    private final LmsCourseMapper lmsCourseMapper;

    public LmsCourseController(LmsCourseService lmsCourseService, LmsCourseMapper lmsCourseMapper) {
        this.lmsCourseService = lmsCourseService;
        this.lmsCourseMapper = lmsCourseMapper;
    }

    @PreAuthorize("hasRole('COACH')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LmsCourseCreatedResponse createCourse(@Valid @RequestBody LmsCourseCreateRequest request){
        return lmsCourseMapper.toResponse(lmsCourseService.createCourse(request));
    }
}
