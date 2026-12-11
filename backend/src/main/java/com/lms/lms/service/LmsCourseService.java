package com.lms.lms.service;

import com.lms.lms.api.dto.*;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.enums.ProgressStatus;
import com.lms.lms.exception.ConflictException;
import com.lms.lms.exception.CourseNotFoundException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.mapper.LmsCourseMapper;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.LmsProgressRepository;
import com.lms.lms.repository.LmsStudentRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class LmsCourseService {
    private final LmsCourseRepository courseRepository;
    private final UserService userService;
    private final LmsStudentRepository lmsStudentRepository;
    private final StudentAccessService studentAccessService;
    private final LmsProgressRepository lmsProgressRepository;

    public LmsCourseService(LmsCourseRepository courseRepository, UserService userService, LmsStudentRepository lmsStudentRepository, StudentAccessService studentAccessService, LmsProgressRepository lmsProgressRepository) {
        this.courseRepository = courseRepository;
        this.userService = userService;
        this.lmsStudentRepository = lmsStudentRepository;
        this.studentAccessService = studentAccessService;
        this.lmsProgressRepository = lmsProgressRepository;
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

    public LmsCourse getCourseForStudent() {
        LmsStudent student = lmsStudentRepository.findById(userService.currentUserId())
                .orElseThrow(() -> new NotFoundException("Student not found."));

        if(student.getLmsClass() == null){
            throw new ConflictException("Student does not belong to a class");
        }

        Long courseId = student.getLmsClass().getCourseId();

        return courseRepository.findWithModulesById(courseId).orElseThrow(() -> new NotFoundException("Course not found.") );
    }


    @Transactional(readOnly = true)
    public LmsTableOfContentsResponse getTableOfContentsByCourseId(Long courseId) {

        if (!studentAccessService.hasCourseAccess(courseId)) {
            throw new AccessDeniedException("Access Denied");
        }

        LmsCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found."));

        Long studentId = userService.currentUserId();

        ProgressCounts courseProgress =
                lmsProgressRepository.getCourseProgressCounts(
                        courseId,
                        studentId,
                        ProgressStatus.DONE
                );

        Map<Long, ProgressCounts> moduleProgress =
                lmsProgressRepository.getModuleProgressCounts(
                        courseId,
                        studentId,
                        ProgressStatus.DONE
                ).stream().collect(Collectors.toMap(
                        GroupedProgressCounts::id,
                        row -> new ProgressCounts(
                                row.totalCodelabs(),
                                row.completedCodelabs()
                        )
                ));

        Map<Long, ProgressCounts> subModuleProgress =
                lmsProgressRepository.getSubModuleProgressCounts(
                        courseId,
                        studentId,
                        ProgressStatus.DONE
                ).stream().collect(Collectors.toMap(
                        GroupedProgressCounts::id,
                        row -> new ProgressCounts(
                                row.totalCodelabs(),
                                row.completedCodelabs()
                        )
                ));


        return LmsCourseMapper.toResponseTableOfContents(
                course,
                courseProgress,
                moduleProgress,
                subModuleProgress
        );

    }
}
