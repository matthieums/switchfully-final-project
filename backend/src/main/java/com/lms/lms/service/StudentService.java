package com.lms.lms.service;

import com.lms.lms.domain.Student;
import com.lms.lms.exception.UserNotFoundException;
import com.lms.lms.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {

    UserService userService;
    StudentRepository studentRepository;

    public StudentService(UserService userService, StudentRepository studentRepository) {
        this.userService = userService;
        this.studentRepository = studentRepository;
    }

    public Student findById() {
        Long id = userService.currentUserId();
        return studentRepository.findById(id)
                .orElseThrow(UserNotFoundException::new);
    }
}
