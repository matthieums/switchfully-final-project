package com.lms.lms.mcp;

import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.mapper.StudentMapper;
import com.lms.lms.service.StudentService;
import com.lms.lms.service.UserService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

@Component
public class UserMcpTools {

    StudentService studentService;
    UserService userService;

    public UserMcpTools(StudentService studentService, UserService userService) {
        this.studentService = studentService;
        this.userService = userService;
    }


    @McpTool(
            name = "switch_my_class",
            description = """
        Switches the authenticated student to another class.
        Explain the consequences and ask for confirmation
        before executing.
        """
    )
    public StudentResponse switchMyClass(Long classId) {
        return StudentMapper.mapToStudentResponse(
                studentService.switchClass(userService.currentUserId(), classId)
        );
    }



}
