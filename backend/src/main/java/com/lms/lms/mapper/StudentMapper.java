package com.lms.lms.mapper;

import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.domain.LmsStudent;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {
    public StudentResponse mapToStudentResponse(LmsStudent student){
        return new StudentResponse(
                student.getId(),
                student.getLmsUser().getFirstname(),
                student.getLmsUser().getLastname(),
                student.getLmsUser().getDisplayName(),
                student.getLmsUser().getEmail(),
                student.getLmsClass() == null ? null :
                        student.getLmsClass().getName()
        );
    }
}
