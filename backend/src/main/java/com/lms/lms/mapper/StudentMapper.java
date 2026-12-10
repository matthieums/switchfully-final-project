package com.lms.lms.mapper;

import com.lms.lms.api.dto.ClassMemberResponse;
import com.lms.lms.api.dto.LmsStudentDetails;
import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.domain.LmsStudent;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StudentMapper {
    public static StudentResponse mapToStudentResponse(LmsStudent student) {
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
    public static List<StudentResponse> mapToStudentResponse(List<LmsStudent> students){
        return students.stream()
                .map(StudentMapper::mapToStudentResponse)
                .toList();
    }

    public static LmsStudentDetails toDetails(LmsStudent student) {
        return new LmsStudentDetails(
                student.getId(),
                student.getLmsUser().getFirstname(),
                student.getLmsUser().getLastname(),
                student.getLmsUser().getDisplayName(),
                student.getLmsUser().getEmail(),
                student.getLmsClass() == null ? null :
                        LmsClassMapper.toResponse(student.getLmsClass())
        );
    }

    public static ClassMemberResponse toClassMember(LmsStudent student) {
        return new ClassMemberResponse(
                student.getId(),
                student.getLmsUser().getDisplayName()
        );
    }

    public static List<ClassMemberResponse> toClassMember(List<LmsStudent> students) {
        return students.stream()
                .map(StudentMapper::toClassMember)
                .toList();
    }
}
