package com.lms.lms.service;

import com.lms.lms.api.dto.LmsCourseCreateRequest;
import com.lms.lms.api.dto.LmsCourseUpdateRequest;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.exception.CourseNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.repository.LmsCourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LmsCourseService {
    private final LmsCourseRepository courseRepository;

    public LmsCourseService(LmsCourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public LmsCourse findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(CourseNotFoundException::new);
    }

    public LmsCourse createCourse(LmsCourseCreateRequest request) {
        LmsCourse course = new LmsCourse(request.name());
        return courseRepository.save(course);
    }

    public LmsCourse updateCourse(LmsCourseUpdateRequest request) {
        LmsCourse course = courseRepository.findById(request.id())
                .orElseThrow(() -> new NotFoundException("Course not found."));

        course.setName(request.name());

        return course;
    }

    public LmsCourse getCourse(long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found."));
    }
}
