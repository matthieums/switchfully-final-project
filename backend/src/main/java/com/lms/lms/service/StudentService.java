package com.lms.lms.service;

import com.lms.lms.api.dto.StudentRegisterRequest;
import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.domain.Student;
import com.lms.lms.api.dto.LmsStudentUpdateRequest;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.domain.LmsUser;
import com.lms.lms.exception.ConflictException;
import com.lms.lms.exception.NotFoundException;
import com.lms.lms.exception.UserNotFoundException;
import com.lms.lms.repository.StudentRepository;
import org.apache.commons.lang3.NotImplementedException;
import com.lms.lms.repository.LmsClassRepository;
import com.lms.lms.repository.LmsStudentRepository;
import com.lms.lms.repository.LmsUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {

    private final LmsClassRepository lmsClassRepository;
    private final LmsUserRepository lmsUserRepository;
    UserService userService;
    LmsStudentRepository lmsStudentRepository;

    public StudentService(UserService userService, LmsStudentRepository lmsStudentRepository, LmsClassRepository lmsClassRepository, LmsUserRepository lmsUserRepository) {
        this.userService = userService;
        this.lmsStudentRepository = lmsStudentRepository;
        this.lmsClassRepository = lmsClassRepository;
        this.lmsUserRepository = lmsUserRepository;
    }

    public LmsStudent findById() {
        Long id = userService.currentUserId();
        return lmsStudentRepository.findById(id)
                .orElseThrow(UserNotFoundException::new);
    }

    public StudentResponse register(StudentRegisterRequest dto) {
        //        Save new user to the database
//        Which repository should I be saving to?
//        As we're using composition, do I need to associate the student with its credentials?
//    -> I create the credentials, then the student, then link both?'
        throw new NotImplementedException();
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
}
