package com.lms.lms.mapper;

import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.domain.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {
    public StudentResponse mapToStudentResponse(Student student){
        return new StudentResponse(
                student.getId(),
                student.getFirstname(),
                student.getLastname(),
                student.getDisplayName(),
                student.getEmail()
        );
    }
}
