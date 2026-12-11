package com.lms.lms.api.controller;

import com.lms.lms.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class IntegrationTestBase {

    @Autowired LmsCodelabCommentRepository codelabCommentRepository;
    @Autowired LmsStudentRepository studentRepository;
    @Autowired LmsClassRepository classRepository;
    @Autowired LmsCourseRepository courseRepository;
    @Autowired LmsCoachRepository coachRepository;
    @Autowired LmsUserRepository userRepository;
    @Autowired LmsModuleRepository moduleRepository;

    @BeforeEach
    @AfterEach
    void cleanDatabase() {
        codelabCommentRepository.deleteAll();
        studentRepository.deleteAll();
        classRepository.deleteAll();
        courseRepository.deleteAll();
        coachRepository.deleteAll();
        userRepository.deleteAll();
    }
}