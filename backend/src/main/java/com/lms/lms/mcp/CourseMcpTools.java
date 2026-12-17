package com.lms.lms.mcp;

import com.lms.lms.api.dto.LmsCourseCreateRequest;
import com.lms.lms.api.dto.LmsCourseDetails;
import com.lms.lms.api.dto.LmsCourseUpdateRequest;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.service.LmsCourseService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class CourseMcpTools {

    private final LmsCourseService lmsCourseService;

    public CourseMcpTools(LmsCourseService lmsCourseService) {
        this.lmsCourseService = lmsCourseService;
    }

    @McpTool(
            name = "create_course",
            description = """
                    Creates a new, empty course in the LMS. A course is a curriculum made of modules;
                    add modules to it afterwards with add_module_to_course.
                    Returns the created course with its generated ID. Only coaches may do this.""")
    public LmsCourseDetails createCourse(
            @McpToolParam(description = "The course to create. Name is required, max 100 characters.", required = true)
            LmsCourseCreateRequest request) {
        LmsCourse course = lmsCourseService.createCourse(request);
        return lmsCourseService.getDetails(course.getId());
    }

    @McpTool(
            name = "update_course",
            description = """
                    Renames an existing course, identified by its ID.
                    Returns the updated course. Only coaches may do this.""")
    public LmsCourseDetails updateCourse(
            @McpToolParam(description = "ID of the course to update.", required = true)
            Long courseId,
            @McpToolParam(description = "The new values for the course. Name is required, max 100 characters.", required = true)
            LmsCourseUpdateRequest request) {
        lmsCourseService.updateCourse(courseId, request);
        return lmsCourseService.getDetails(courseId);
    }

    @McpTool(
            name = "add_module_to_course",
            description = """
                    Adds an EXISTING module to a course. This does not create a new module;
                    both the course and the module must already exist.
                    Adding a module that is already in the course has no effect.
                    Returns the course with its updated list of modules. Only coaches may do this.""")
    public LmsCourseDetails addModule(
            @McpToolParam(description = "ID of the course to add the module to.", required = true)
            Long courseId,
            @McpToolParam(description = "ID of the existing module to add.", required = true)
            Long moduleId) {
        lmsCourseService.addModule(courseId, moduleId);
        return lmsCourseService.getDetails(courseId);
    }
}