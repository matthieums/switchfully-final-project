package com.lms.lms.service;

import com.lms.lms.api.dto.LmsCourseCreateRequest;
import com.lms.lms.api.dto.LmsCourseDetails;
import com.lms.lms.api.dto.LmsCourseUpdateRequest;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.exception.ConflictException;
import com.lms.lms.exception.CourseNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.mapper.LmsCourseDetailsMapper;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.LmsModuleRepository;
import com.lms.lms.repository.LmsStudentRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LmsCourseService {
    private final LmsCourseRepository courseRepository;
    private final UserService userService;
    private final LmsStudentRepository lmsStudentRepository;
    private final LmsCourseDetailsMapper courseDetailsMapper;
    private final LmsModuleRepository lmsModuleRepository;

    public LmsCourseService(LmsCourseRepository courseRepository, UserService userService, LmsStudentRepository lmsStudentRepository, LmsCourseDetailsMapper courseDetailsMapper, LmsModuleRepository lmsModuleRepository) {
        this.courseRepository = courseRepository;
        this.userService = userService;
        this.lmsStudentRepository = lmsStudentRepository;
        this.courseDetailsMapper = courseDetailsMapper;
        this.lmsModuleRepository = lmsModuleRepository;
    }

    public LmsCourse findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(CourseNotFoundException::new);
    }

    public LmsCourse createCourse(LmsCourseCreateRequest request) {
        LmsCourse course = new LmsCourse(request.name());
        return courseRepository.save(course);
    }

    public LmsCourse updateCourse(Long id, LmsCourseUpdateRequest request) {
        LmsCourse course = courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Course not found."));

        course.setName(request.name());

        return course;
    }

    public LmsCourseDetails getCourseOfCurrentStudent() {
        LmsStudent student = lmsStudentRepository.findById(userService.currentUserId())
                .orElseThrow(() -> new NotFoundException("Student not found."));

        if (student.getLmsClass() == null) {
            throw new ConflictException("Student does not belong to a class");
        }

        Long courseId = student.getLmsClass().getCourseId();

        return courseRepository.findWithModulesById(courseId)
                .map(courseDetailsMapper::toDetails)
                .orElseThrow(() -> new NotFoundException("Course not found."));
    }



    public void addModule(Long courseId, Long moduleId) {
        LmsCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found."));

        LmsModule module = lmsModuleRepository.findById(moduleId)
                .orElseThrow(() -> new NotFoundException("Module not found."));

        course.addModule(module);
    }

    public List<LmsCourse> getAll() {
        return courseRepository.findAll();
    }

    @PreAuthorize("""
    hasRole('COACH') or
    (hasRole('STUDENT') and
    @studentAccessService.hasCourseAccess(#courseId))
    """)
    @Transactional(readOnly = true)
    public LmsCourseDetails getDetails(Long courseId) {
        return courseDetailsMapper.toDetails(courseRepository.findById(courseId)
                .orElseThrow(CourseNotFoundException::new));
    }

    public void removeModule(Long courseId, Long moduleId) {
        LmsCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found."));

        LmsModule module = lmsModuleRepository.findById(moduleId)
                .orElseThrow(() -> new NotFoundException("Module not found."));

        course.removeModule(module);
    }
}
