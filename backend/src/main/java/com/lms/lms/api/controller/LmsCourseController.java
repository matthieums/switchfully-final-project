package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsCourseCreatedResponse;
import com.lms.lms.api.dto.LmsCourseCreateRequest;
import com.lms.lms.api.dto.LmsCourseIncludeModulesResponse;
import com.lms.lms.api.dto.LmsCourseUpdateRequest;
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
    public LmsCourseCreatedResponse createCourse(@Valid @RequestBody LmsCourseCreateRequest request) {
        return lmsCourseMapper.toResponse(lmsCourseService.createCourse(request));
    }

    @PutMapping("/{courseId}/modules/{moduleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addModule(@PathVariable Long courseId, @PathVariable Long moduleId) {
        lmsCourseService.addModule(courseId, moduleId);
    }

    @PreAuthorize("hasRole('COACH')")
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public LmsCourseCreatedResponse updateCourse(@PathVariable Long id,
                                                 @Valid @RequestBody LmsCourseUpdateRequest request) {
        return lmsCourseMapper.toResponse(lmsCourseService.updateCourse(id, request));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping(path = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public LmsCourseIncludeModulesResponse getCourseForStudent() {
        return lmsCourseMapper.toResponseIncludeModules(lmsCourseService.getCourseForStudent());
    }

    @PreAuthorize("hasRole('COACH')")
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public LmsCourseIncludeModulesResponse getCourse(@PathVariable Long id) {
        return lmsCourseMapper.toResponseIncludeModules(lmsCourseService.findById(id));
    }
}
