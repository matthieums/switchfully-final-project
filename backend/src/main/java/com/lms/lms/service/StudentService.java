package com.lms.lms.service;

import com.lms.lms.api.dto.StudentRegisterRequest;
import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.domain.Student;
import com.lms.lms.exception.UserNotFoundException;
import com.lms.lms.repository.StudentRepository;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {

    UserService userService;
    StudentRepository studentRepository;

    public StudentService(UserService userService, StudentRepository studentRepository) {
        this.userService = userService;
        this.studentRepository = studentRepository;
    }

    public Student findById() {
        Long id = userService.currentUserId();
        return studentRepository.findById(id)
                .orElseThrow(UserNotFoundException::new);
    }

    public StudentResponse register(StudentRegisterRequest dto) {
        //        Save new user to the database
//        Which repository should I be saving to?
//        As we're using composition, do I need to associate the student with its credentials?
//    -> I create the credentials, then the student, then link both?'
        throw new NotImplementedException();
    }
}
