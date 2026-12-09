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

    @Autowired private LmsStudentRepository studentRepository;
    @Autowired private LmsClassRepository classRepository;
    @Autowired private LmsCourseRepository courseRepository;
    @Autowired private LmsCoachRepository coachRepository;
    @Autowired private LmsUserRepository userRepository;
    @Autowired private LmsCodelabCommentRepository codelabCommentRepository;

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