package com.lms.lms.service;

import com.lms.lms.api.dto.LmsCourseCreateRequest;
import com.lms.lms.api.dto.LmsCourseDetails;
import com.lms.lms.api.dto.LmsCourseUpdateRequest;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.exception.ConflictException;
import com.lms.lms.exception.CourseNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.LmsStudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class LmsCourseService {
    private final LmsCourseRepository courseRepository;
    private final UserService userService;
    private final LmsStudentRepository lmsStudentRepository;

    public LmsCourseService(LmsCourseRepository courseRepository, UserService userService, LmsStudentRepository lmsStudentRepository) {
        this.courseRepository = courseRepository;
        this.userService = userService;
        this.lmsStudentRepository = lmsStudentRepository;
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

    public LmsCourse getCourseOfCurrentStudent() {
        LmsStudent student = lmsStudentRepository.findById(userService.currentUserId())
                .orElseThrow(() -> new NotFoundException("Student not found."));

        if(student.getLmsClass() == null){
            throw new ConflictException("Student does not belong to a class");
        }

        Long courseId = student.getLmsClass().getCourseId();

        return courseRepository.findWithModulesById(courseId).orElseThrow(() -> new NotFoundException("Course not found.") );
    }

    public List<LmsCourse> getAll() {
        return courseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public LmsCourse getDetails(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(CourseNotFoundException::new);
    }
}
