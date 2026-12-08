package com.lms.lms.service;

import com.lms.lms.api.dto.LmsCourseCreateRequest;
import com.lms.lms.api.dto.LmsCourseUpdateRequest;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.exception.ConflictException;
import com.lms.lms.exception.CourseNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.repository.LmsClassRepository;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.LmsStudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LmsCourseService {
    private final LmsCourseRepository courseRepository;
    private final UserService userService;
    private final LmsStudentRepository lmsStudentRepository;
    private final LmsClassRepository lmsClassRepository;

    public LmsCourseService(LmsCourseRepository courseRepository, UserService userService, LmsStudentRepository lmsStudentRepository, LmsClassRepository lmsClassRepository) {
        this.courseRepository = courseRepository;
        this.userService = userService;
        this.lmsStudentRepository = lmsStudentRepository;
        this.lmsClassRepository = lmsClassRepository;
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

    public LmsCourse getCourseForStudent() {
        LmsStudent student = lmsStudentRepository.findById(userService.currentUserId())
                .orElseThrow(() -> new NotFoundException("Student not found."));

        if(student.getLmsClass() == null){
            throw new ConflictException("Student does not belong to a class");
        }

        Long classId = student.getLmsClass().getId();
        LmsClass lmsClass = lmsClassRepository.findById(classId)
                .orElseThrow(() -> new NotFoundException("Class not found."));

        return findById(lmsClass.getCourseId());
    }
}
