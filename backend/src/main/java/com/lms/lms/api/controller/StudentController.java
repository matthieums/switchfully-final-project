package com.lms.lms.api.controller;

import com.lms.lms.api.dto.StudentRegisterRequest;
import com.lms.lms.api.dto.LmsStudentUpdateRequest;
import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.mapper.StudentMapper;
import com.lms.lms.service.StudentService;
import com.lms.lms.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/students")
public class StudentController {

    StudentService studentService;
    StudentMapper studentMapper;


    public StudentController(StudentService studentService, StudentMapper studentMapper) {
        this.studentService = studentService;
        this.studentMapper = studentMapper;
    }

    @PreAuthorize("hasRole('STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/me")
    public StudentResponse getMyProfile() {
        return studentMapper.mapToStudentResponse(studentService.findById());
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse register(StudentRegisterRequest dto) {
        return studentService.register(dto);
    }
    @PreAuthorize("hasRole('STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    @PutMapping
    public StudentResponse updateProfile(@RequestBody @Valid LmsStudentUpdateRequest request){
        return studentMapper.mapToStudentResponse(studentService.update(request));
    }


}
