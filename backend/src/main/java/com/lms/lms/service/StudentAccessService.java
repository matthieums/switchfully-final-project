package com.lms.lms.service;

import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.repository.LmsStudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentAccessService {

    private final LmsStudentRepository studentRepository;
    private final UserService userService;

    public StudentAccessService(LmsStudentRepository studentRepository, UserService userService) {
        this.studentRepository = studentRepository;
        this.userService = userService;
    }

    public boolean hasCourseAccess(long courseId) {
        return studentRepository.findById(userService.currentUserId())
                .map(LmsStudent::getLmsClass)
                .map(LmsClass::getCourse)
                .map(c -> c.getId().equals(courseId))
                .orElse(false);
    }

    public boolean hasModuleAccess(long moduleId) {
        return studentRepository.findById(userService.currentUserId())
                .map(LmsStudent::getLmsClass)
                .map(LmsClass::getCourse)
                .map(LmsCourse::getModules)
                .map(modules -> modules.stream()
                        .anyMatch(module -> module.getId().equals(moduleId)))
                .orElse(false);
    }

    public boolean hasSubmoduleAccess(long subModuleId) {
        return studentRepository.findById(userService.currentUserId())
                .map(LmsStudent::getLmsClass)
                .map(LmsClass::getCourse)
                .map(LmsCourse::getModules)
                .map(modules -> modules.stream()
                        .flatMap(module -> module.getSubModules().stream())
                .anyMatch(sub -> sub.getId().equals(subModuleId)))
                .orElse(false);
    }

    public boolean hasCodelabAccess(long codelabId) {
        return studentRepository.findById(userService.currentUserId())
                .map(LmsStudent::getLmsClass)
                .map(LmsClass::getCourse)
                .map(LmsCourse::getModules)
                .map(modules -> modules.stream()
                        .flatMap(module -> module.getSubModules().stream())
                        .flatMap(subModule -> subModule.getCodelabs().stream())
                        .anyMatch(codelab -> codelab.getId().equals(codelabId)))
                .orElse(false);
    }


}
