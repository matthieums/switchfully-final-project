package com.lms.lms.mcp;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassOverviewResponse;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.service.LmsClassService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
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
                    Creates a new class (a group of students following a course together).
                    The current user is automatically added as the class's coach.
                    A course can be linked now via courseId, or later with assign_course_to_class.
                    Returns the created class with its generated ID. Only coaches may do this.""")
    public ClassResponse createClass(
            @McpToolParam(description = "The class to create: a name (required, max 100 characters) and an optional courseId of an existing course.", required = true)
            ClassCreateRequest request) {
        return lmsClassService.createClass(request);
    }

    @McpTool(
            name = "assign_course_to_class",
            description = """
                    Links an EXISTING course to an existing class. A class follows exactly one course,
                    so this replaces any course the class was already following.
                    Returns the class overview after the change. Only coaches may do this.""")
    public ClassOverviewResponse assignCourse(
            @McpToolParam(description = "ID of the class.", required = true)
            Long classId,
            @McpToolParam(description = "ID of the course the class should follow.", required = true)
            Long courseId) {
        lmsClassService.assignCourse(classId, courseId);
        return lmsClassService.classOverview(classId);
    }

    @McpTool(
            name = "get_class_overview",
            description = """
                    Gets the full overview of one class: its name, course, coaches and students.
                    Use this to answer questions like "who is in class X?" or "who coaches class X?".""")
    public ClassOverviewResponse getClassOverview(
            @McpToolParam(description = "ID of the class.", required = true)
            Long classId) {
        return lmsClassService.classOverview(classId);
    }

    @McpTool(
            name = "list_my_classes",
            description = """
                    Lists the classes of the current user: the classes they coach if they are a coach,
                    or the class they belong to if they are a student.""")
    public List<ClassResponse> listMyClasses() {
        return lmsClassService.classesForCurrentUser();
    }

    @McpTool(
            name = "list_all_classes",
            description = """
                    Lists every class in the LMS, sorted by name, with their IDs.
                    Use this to find a class's ID from its name before calling another tool.""")
    public List<ClassResponse> listAllClasses() {
        return lmsClassService.availableClasses();
    }
}