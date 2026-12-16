package com.lms.lms.mcp;

import com.lms.lms.api.dto.LmsCourseDetails;
import com.lms.lms.service.LmsCourseService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

@Component
public class CourseMcpTools {

    LmsCourseService lmsCourseService;

    public CourseMcpTools(LmsCourseService lmsCourseService) {
        this.lmsCourseService = lmsCourseService;
    }


    @McpTool(
            name = "create_course",
            description = "a coach creates a module"
    )
    public void createCourse(){ }


    @McpTool(
            name = "add_module",
            description = "a coach creates a module"
    )
    public void addModule(){ }



    @McpTool(
            name = "update_course",
            description = "a coach creates a module"
    )
    public void updateCourse(){ }









}
