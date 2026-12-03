package com.lms.lms.service;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.mapper.LmsClassMapper;
import com.lms.lms.repository.LmsClassRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LmsClassService {
    private final LmsClassRepository classRepository;
    private final LmsCourseService courseService;

    public LmsClassService(LmsClassRepository classRepository, LmsCourseService courseService) {
        this.classRepository = classRepository;
        this.courseService = courseService;
    }

    public ClassResponse createClass(ClassCreateRequest dto) {
        LmsCourse course = dto.courseId() == null ? null : courseService.findById(dto.courseId());

        LmsClass newClass = new LmsClass(
                dto.name(),
                course
        );

        return LmsClassMapper.toResponse(classRepository.save(newClass));

    }
}
