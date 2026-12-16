package com.lms.lms.api.controller;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.api.dto.ClassOverviewResponse;
import com.lms.lms.service.LmsClassService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

import java.util.List;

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
    public ClassResponse createClass(@Valid @RequestBody ClassCreateRequest dto) {
        return lmsClassService.createClass(dto);
    }

    @PreAuthorize("hasAnyRole('STUDENT', 'COACH')")
    @GetMapping(path = "/{id}",produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public ClassOverviewResponse overview(@PathVariable Long id) {
        return lmsClassService.classOverview(id);
    }

    @PreAuthorize("hasAnyRole('STUDENT','COACH')")
    @GetMapping
    public List<ClassResponse> myClasses() {
        return lmsClassService.classesForCurrentUser();
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/available")
    public List<ClassResponse> available() {
        return lmsClassService.availableClasses();
    }

    @PreAuthorize("hasRole('COACH')")
    @PutMapping("/{classId}/courses/{courseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignCourse(@PathVariable Long classId, @PathVariable Long courseId){
        lmsClassService.assignCourse(classId, courseId);
    }

}
