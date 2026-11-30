package com.lms.lms.api.controller;

import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.mapper.StudentMapper;
import com.lms.lms.service.StudentService;
import com.lms.lms.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/students")
public class StudentController {

    UserService userService;
    StudentService studentService;
    StudentMapper studentMapper;

    public StudentController(UserService userService, StudentService studentService, StudentMapper studentMapper) {
        this.userService = userService;
        this.studentService = studentService;
        this.studentMapper = studentMapper;
    }

    @GetMapping("/me")
    public StudentResponse getMyProfile() {
        Long id = userService.currentUserId();
        return studentMapper.mapToStudentResponse(studentService.findById(id));
    }


}
