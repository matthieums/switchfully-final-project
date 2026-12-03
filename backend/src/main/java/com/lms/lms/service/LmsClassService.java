package com.lms.lms.service;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassCreatedResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.mapper.LmsClassMapper;
import com.lms.lms.repository.LmsClassRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class LmsClassService {
    private final LmsClassRepository classRepository;
    private final LmsCourseService courseService;
    private final UserService userService;
    private final LmsCoachService lmsCoachService;

    public LmsClassService(LmsClassRepository classRepository, LmsCourseService courseService, UserService userService, LmsCoachService lmsCoachService) {
        this.classRepository = classRepository;
        this.courseService = courseService;
        this.userService = userService;
        this.lmsCoachService = lmsCoachService;
    }

    @Transactional
    public ClassCreatedResponse createClass(ClassCreateRequest dto) {
        LmsCourse course = dto.courseId() == null
            ? null
            : courseService.findById(dto.courseId());

        Long currentUserId = userService.currentUserId();
        LmsCoach coach = lmsCoachService.findById(currentUserId);

        LmsClass newClass = new LmsClass(
                dto.name(),
                course
        );

        newClass.addCoach(coach);

        LmsClass savedClass = classRepository.save(newClass);

        return LmsClassMapper.toResponse(savedClass);
    }
}
