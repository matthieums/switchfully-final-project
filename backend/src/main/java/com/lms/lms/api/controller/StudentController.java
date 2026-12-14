package com.lms.lms.api.controller;

import com.lms.lms.api.dto.*;
import com.lms.lms.mapper.StudentMapper;
import com.lms.lms.service.StudentService;
import com.lms.lms.service.UserService;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/students")
public class StudentController {
    UserService userService;
    StudentService studentService;


    public StudentController(StudentService studentService, UserService userService) {
        this.studentService = studentService;
        this.userService = userService;
    }

    @PreAuthorize("hasRole('STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/me")
    public LmsStudentDetails getMyProfile() {
        Long id = userService.currentUserId();
        return StudentMapper.toDetails(studentService.findById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse register(StudentRegisterRequest dto) {
        throw new NotImplementedException();
    }

    @PreAuthorize("hasRole('STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    @PutMapping
    public StudentResponse updateProfile(@RequestBody @Valid LmsStudentUpdateRequest request){
        return StudentMapper.mapToStudentResponse(studentService.update(request));
    }

    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/{id}")
    public LmsStudentDetails getStudentDetails(@PathVariable Long id) {
        return studentService.getDetails(id);
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PutMapping("/me/class")
    public StudentResponse switchClass(@Valid @RequestBody LmsClassSwitchRequest request) {
        Long id = userService.currentUserId();
        return StudentMapper.mapToStudentResponse(studentService.switchClass(id, request.classId()));
    }

}
