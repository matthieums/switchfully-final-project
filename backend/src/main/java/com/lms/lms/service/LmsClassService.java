package com.lms.lms.service;

import com.lms.lms.api.dto.*;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.exception.LmsClassNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.mapper.LmsClassMapper;
import com.lms.lms.repository.LmsClassRepository;
import com.lms.lms.repository.LmsCourseRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Comparator;
import java.util.List;

@Service
@Validated
public class LmsClassService {
    private final LmsClassRepository classRepository;
    private final LmsCourseService courseService;
    private final UserService userService;
    private final LmsCoachService lmsCoachService;
    private final StudentService studentService;
    private final AuthorizationService authorizationService;
    private final LmsCourseRepository lmsCourseRepository;


    public LmsClassService(LmsClassRepository classRepository, LmsCourseService courseService, UserService userService, LmsCoachService lmsCoachService, StudentService studentService, AuthorizationService authorizationService, LmsCourseRepository lmsCourseRepository) {
        this.classRepository = classRepository;
        this.courseService = courseService;
        this.userService = userService;
        this.lmsCoachService = lmsCoachService;
        this.studentService = studentService;
        this.authorizationService = authorizationService;
        this.lmsCourseRepository = lmsCourseRepository;
    }

    @PreAuthorize("hasRole('COACH')")
    @Transactional
    public ClassResponse createClass(@NotNull @Valid ClassCreateRequest dto) {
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

    @PreAuthorize("hasAnyRole('STUDENT', 'COACH')")
    @Transactional(readOnly = true)
    public ClassOverviewResponse classOverview(Long id) {
        LmsClass lmsClass = getClassById(id);
        authorizationService.assertCanViewClassDetails(lmsClass);
        List<LmsStudent> students = studentService.getStudentsFromClass(lmsClass.getId());
        List<LmsCoach> coaches = lmsCoachService.getCoachesFromClass(lmsClass.getId());


        return LmsClassMapper.toOverviewResponse(lmsClass, students, coaches);
    }

    private LmsClass getClassById(Long id) {
        return classRepository.findById(id)
                .orElseThrow(LmsClassNotFoundException::new);
    }

    @PreAuthorize("hasAnyRole('STUDENT', 'COACH')")
    @Transactional(readOnly = true)
    public List<ClassResponse> classesForCurrentUser() {
        Long userId = userService.currentUserId();
        List<LmsClass> classes = userService.currentUserIsCoach()
                ? classRepository.findByCoachId(userId)
                : classRepository.findByStudentId(userId);
        return classes.stream().map(LmsClassMapper::toResponse).toList();
    }

    @PreAuthorize("hasRole('STUDENT')")
    @Transactional(readOnly = true)
    public List<ClassResponse> availableClasses() {
        return classRepository.findAll().stream()
                .sorted(Comparator.comparing(LmsClass::getName, String.CASE_INSENSITIVE_ORDER))
                .map(LmsClassMapper::toResponse)
                .toList();
    }

    @PreAuthorize("hasRole('COACH')")
    @Transactional
    public void assignCourse(Long classId, Long courseId) {
        LmsClass lmsClass = classRepository.findById(classId)
                .orElseThrow(() -> new NotFoundException("Class not found."));

        LmsCourse lmsCourse = lmsCourseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found."));

        lmsClass.setCourse(lmsCourse);
    }
}
