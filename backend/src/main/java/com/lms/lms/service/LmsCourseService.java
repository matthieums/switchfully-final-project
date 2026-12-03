package com.lms.lms.service;

import com.lms.lms.domain.LmsCourse;
import com.lms.lms.exception.CourseNotFoundException;
import com.lms.lms.repository.LmsCourseRepository;
import org.springframework.stereotype.Service;

@Service
public class LmsCourseService {
    private final LmsCourseRepository courseRepository;

    public LmsCourseService(LmsCourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public LmsCourse findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(CourseNotFoundException::new);
    }
}
