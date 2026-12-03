package com.lms.lms.service;

import com.lms.lms.domain.LmsCourse;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.LmsModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LmsCourseService {
    private final LmsCourseRepository courseRepository;

    public LmsCourseService(LmsCourseRepository courseRepository, LmsModuleRepository moduleRepository) {
        this.courseRepository = courseRepository;
    }

    public LmsCourse findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Course not found."));
    }
}
