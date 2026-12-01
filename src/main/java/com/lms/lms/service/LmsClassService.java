package com.lms.lms.service;

import com.lms.lms.api.dto.ClassRequest;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.exception.CourseNotFoundException;
import com.lms.lms.mapper.LmsClassMapper;
import com.lms.lms.repository.LmsClassRepository;
import com.lms.lms.repository.LmsCourseRepository;
import org.springframework.stereotype.Service;

@Service
public class LmsClassService {
    private final LmsClassRepository classRepository;
    private final LmsCourseRepository courseRepository;

    public LmsClassService(LmsClassRepository classRepository, LmsCourseRepository courseRepository) {
        this.classRepository = classRepository;
        this.courseRepository = courseRepository;
    }

    public ClassResponse createClass(ClassRequest dto) {
        LmsCourse course = courseRepository.findById(dto.course_id())
                .orElseThrow(() -> new CourseNotFoundException("Course not found."));

        LmsClass newClass = new LmsClass(
                dto.name(),
                course
        );

        return LmsClassMapper.toDto(classRepository.save(newClass));

    }
}
