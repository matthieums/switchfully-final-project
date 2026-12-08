package com.lms.lms.service;

import com.lms.lms.api.dto.*;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.exception.ForbiddenException;
import com.lms.lms.exception.LmsClassNotFoundException;
import com.lms.lms.mapper.LmsClassMapper;
import com.lms.lms.repository.LmsClassRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LmsClassService {
    private final LmsClassRepository classRepository;
    private final LmsCourseService courseService;
    private final UserService userService;
    private final LmsCoachService lmsCoachService;
    private final StudentService studentService;

    public LmsClassService(LmsClassRepository classRepository, LmsCourseService courseService, UserService userService, LmsCoachService lmsCoachService, StudentService studentService) {
        this.classRepository = classRepository;
        this.courseService = courseService;
        this.userService = userService;
        this.lmsCoachService = lmsCoachService;
        this.studentService = studentService;
    }

    @Transactional
    public ClassResponse createClass(ClassCreateRequest dto) {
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

    public ClassOverviewResponse classOverview(Long id) {
        LmsClass lmsClass = getClassById(id);
        List<LmsStudent> students = studentService.getStudentsFromClass(lmsClass.getId());
        List<LmsCoach> coaches = lmsCoachService.getCoachesFromClass(lmsClass.getId());

        Long userId = userService.currentUserId();

        // Checks if a coach or student is listed in the classes users
        //  If not, he shouldn't be able to see the class overview
        boolean allowed = userService.currentUserIsCoach()
                ? lmsCoachService.getCoachesFromClass(lmsClass.getId()).stream()
                .anyMatch(c -> c.getId().equals(userId))
                : studentService.getStudentsFromClass(lmsClass.getId()).stream()
                .anyMatch(s -> s.getId().equals(userId));

        if (!allowed) throw new ForbiddenException("You cannot view this class.");

        return LmsClassMapper.toOverviewResponse(lmsClass, students, coaches);
    }

    private LmsClass getClassById(Long id) {
        return classRepository.findById(id)
                .orElseThrow(LmsClassNotFoundException::new);
    }

}
