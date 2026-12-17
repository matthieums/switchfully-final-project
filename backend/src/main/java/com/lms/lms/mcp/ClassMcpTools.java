package com.lms.lms.mcp;

import com.lms.lms.api.dto.*;
import com.lms.lms.service.LmsClassService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ClassMcpTools {

    private final LmsClassService lmsClassService;

    public ClassMcpTools(LmsClassService lmsClassService) {
        this.lmsClassService = lmsClassService;
    }

    @McpTool(
            name = "create_class",
            description = """
                    Coach-only. Creates a new class.
                    The authenticated coach is automatically attached to it.
                    Ask whether a course should be assigned.
                    Use get_courses to find the course ID if necessary.
                    """
    )
    public ClassResponse createClass(
            ClassCreateRequest request
    ) {
        return lmsClassService.createClass(request);
    }

    @McpTool(
            name = "get_my_classes",
            description = """
                    Returns the classes belonging to the authenticated user.
                    Available to both students and coaches.
                    """
    )
    public List<ClassResponse> getMyClasses() {
        return lmsClassService.classesForCurrentUser();
    }

    @McpTool(
            name = "get_available_classes",
            description = """
                    Student-only. Returns all available classes.
                    Use this tool to find a class ID before switching classes.
                    """
    )
    public List<ClassResponse> getAvailableClasses() {
        return lmsClassService.availableClasses();
    }

    @McpTool(
            name = "get_class_details",
            description = """
                    Returns a class overview, including its course,
                    students and coaches.
                    Users can only view classes they belong to.
                    Use get_my_classes to find the class ID.
                    """
    )
    public ClassOverviewResponse getClassDetails(Long classId) {
        return lmsClassService.classOverview(classId);
    }

    @McpTool(
            name = "assign_course",
            description = """
                    Coach-only. Assigns an existing course to a class.
                    This may replace the currently assigned course and
                    affect the learning content of every student in that class.
                    Use get_my_classes and get_courses to find the IDs.
                    Explain the consequences and ask for confirmation
                    before executing.
                    """
    )
    public String assignCourse(
            Long classId,
            Long courseId
    ) {
        lmsClassService.assignCourse(classId, courseId);

        return "Course " + courseId
                + " successfully assigned to class " + classId;
    }
}