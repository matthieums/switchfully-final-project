package com.lms.lms.service;

import com.lms.lms.domain.LmsStudent;
import com.lms.lms.exception.UserNotFoundException;
import com.lms.lms.repository.LmsStudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {

    UserService userService;
    LmsStudentRepository lmsStudentRepository;

    public StudentService(UserService userService, LmsStudentRepository lmsStudentRepository) {
        this.userService = userService;
        this.lmsStudentRepository = lmsStudentRepository;
    }

    public LmsStudent findById() {
        Long id = userService.currentUserId();
        return lmsStudentRepository.findById(id)
                .orElseThrow(UserNotFoundException::new);
    }
}
