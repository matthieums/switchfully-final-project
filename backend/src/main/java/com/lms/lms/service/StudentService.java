package com.lms.lms.service;

import com.lms.lms.api.dto.LmsStudentDetails;
import com.lms.lms.api.dto.LmsStudentUpdateRequest;
import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.domain.LmsUser;
import com.lms.lms.exception.ConflictException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.exception.UserNotFoundException;
import com.lms.lms.mapper.StudentMapper;
import com.lms.lms.repository.LmsClassRepository;
import com.lms.lms.repository.LmsStudentRepository;
import com.lms.lms.repository.LmsUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StudentService {

    private final LmsClassRepository lmsClassRepository;
    private final LmsUserRepository lmsUserRepository;
    LmsStudentRepository lmsStudentRepository;

    public StudentService(LmsStudentRepository lmsStudentRepository, LmsClassRepository lmsClassRepository, LmsUserRepository lmsUserRepository) {
        this.lmsStudentRepository = lmsStudentRepository;
        this.lmsClassRepository = lmsClassRepository;
        this.lmsUserRepository = lmsUserRepository;
    }

    public LmsStudent findById(Long id) {
        return lmsStudentRepository.findById(id)
                .orElseThrow(UserNotFoundException::new);
    }

    public void ensureStudent(LmsUser user) {
        if (!lmsStudentRepository.existsById(user.getId())) {
            lmsStudentRepository.save(new LmsStudent(user));
        }
    }

    public LmsStudent update(LmsStudentUpdateRequest request) {
        LmsStudent student = lmsStudentRepository.findById(request.id())
                .orElseThrow(() -> new NotFoundException("Student not found."));

        LmsClass lmsClass = null;
        if(request.lmsClassId() != null){
            lmsClass = lmsClassRepository.findById(request.lmsClassId())
                    .orElseThrow(() -> new NotFoundException("Class not found."));
        }

        if(lmsUserRepository.existsByEmailAndIdNot(request.email(), request.id())){
            throw new ConflictException("Email already exists.");
        }

        LmsUser user = student.getLmsUser();
        user.setDisplayName(request.displayName());
        user.setFirstname(request.firstname());
        user.setLastname(request.lastname());
        user.setEmail(request.email());
        student.setLmsClass(lmsClass);

        return student;
    }

    public List<LmsStudent> getStudentsFromClass(Long id) {
        return lmsStudentRepository.findLmsStudentsByLmsClassId(id);
    }

    public LmsStudentDetails getDetails(Long id) {
        LmsStudent student = lmsStudentRepository.findById(id)
                .orElseThrow(UserNotFoundException::new);

        return StudentMapper.toDetails(student);
    }

    public LmsStudent switchClass(Long studentId, Long classId) {
        LmsStudent student = lmsStudentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found."));
        LmsClass target = lmsClassRepository.findById(classId)
                .orElseThrow(() -> new NotFoundException("Class not found."));
        student.setLmsClass(target);
        return student;
    }

}
