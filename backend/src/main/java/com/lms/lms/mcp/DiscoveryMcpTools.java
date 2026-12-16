package com.lms.lms.mcp;

import com.lms.lms.api.dto.*;
import com.lms.lms.mapper.LmsCourseMapper;
import com.lms.lms.mapper.LmsModuleMapper;
import com.lms.lms.service.LmsCodelabService;
import com.lms.lms.service.LmsCourseService;
import com.lms.lms.service.LmsModuleService;
import com.lms.lms.service.LmsSubModuleService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/*
 * Replace the existing empty DiscoveryMcpTools class.
 * Complete the service additions and authorization checklist before enabling.
 * Remove the three moved tool methods from their original MCP classes.
 */
@Component
public class DiscoveryMcpTools {

    private final LmsCourseService lmsCourseService;
    private final LmsModuleService lmsModuleService;
    private final LmsSubModuleService lmsSubModuleService;
    private final LmsCodelabService lmsCodelabService;
    private final LmsCourseMapper lmsCourseMapper;
    private final LmsModuleMapper lmsModuleMapper;

    public DiscoveryMcpTools(
            LmsCourseService lmsCourseService,
            LmsModuleService lmsModuleService,
            LmsSubModuleService lmsSubModuleService,
            LmsCodelabService lmsCodelabService,
            LmsCourseMapper lmsCourseMapper,
            LmsModuleMapper lmsModuleMapper
    ) {
        this.lmsCourseService = lmsCourseService;
        this.lmsModuleService = lmsModuleService;
        this.lmsSubModuleService = lmsSubModuleService;
        this.lmsCodelabService = lmsCodelabService;
        this.lmsCourseMapper = lmsCourseMapper;
        this.lmsModuleMapper = lmsModuleMapper;
    }

    @McpTool(
            name = "get_courses",
            description = """
                    Coach-only. Returns all existing courses with their IDs and names.
                    Use this tool to find a course ID by name before updating a
                    course or attaching a module. Ask for clarification if multiple
                    courses match.
                    """
    )
    public List<LmsCourseCreatedResponse> getCourses() {
        return lmsCourseMapper.toResponse(lmsCourseService.getAll());
    }

    @McpTool(
            name = "get_all_modules",
            description = """
                    Coach-only. Returns all existing modules with their IDs and names,
                    including standalone modules. Use this tool to find a module ID
                    by name before updating or attaching a module or creating a
                    submodule. Ask for clarification if multiple modules match.
                    """
    )
    public List<LmsModuleResponse> getAllModules() {
        return lmsModuleMapper.moduleListToResponse(lmsModuleService.getAll());
    }

    @McpTool(
            name = "get_sub_modules",
            description = """
                    Coach-only. Returns all existing submodules with their IDs and
                    names, including standalone submodules. Use this tool to find a
                    submodule ID by name. Ask for clarification if multiple match.
                    """
    )
    public ListOverviewLmsSubModulesResponse getSubModules() {
        return lmsSubModuleService.getAllLmsSubModules();
    }

    @McpTool(
            name = "get_codelabs",
            description = """
                    Coach-only. Returns all existing codelabs with their IDs and names,
                    including standalone codelabs. Use this tool to find a codelab ID
                    by name. Use get_codelab_details to retrieve its content.
                    Ask for clarification if multiple codelabs match.
                    """
    )
    public List<CodelabResponse> getCodelabs() {
        return lmsCodelabService.getAllCodelabs();
    }

    @McpTool(
            name = "get_course_details",
            description = """
                    Returns a course's complete hierarchy of modules, submodules and
                    codelabs with IDs and names. Coaches may view any course. Students
                    may view only their assigned course and should normally use
                    get_my_course instead.
                    """
    )
    public LmsCourseDetails getCourseDetails(
            @McpToolParam(description = "ID of the course to retrieve.")
            Long courseId
    ) {
        return lmsCourseService.getDetails(courseId);
    }

    @McpTool(
            name = "get_module_details",
            description = """
                    Coach-only. Returns a module's ID, name and its submodules with their
                    IDs and names. If only a module name is known, use get_all_modules
                    to find the ID. Students can find their modules via get_my_course.
                    """
    )
    public LmsModuleResponse getModuleDetails(
            @McpToolParam(description = "ID of the module to retrieve.")
            Long moduleId
    ) {
        return lmsModuleService.getModuleDetails(moduleId);
    }

    @McpTool(
            name = "get_sub_module_details",
            description = """
                    Coach-only. Returns a submodule's ID, name and its codelabs with
                    their IDs and names. Use get_sub_modules to find an unknown
                    submodule ID. Students can find their submodules via get_my_course.
                    """
    )
    public LmsSubModuleIncludeCodelabsResponse getSubModuleDetails(
            @McpToolParam(description = "ID of the submodule to retrieve.")
            Long subModuleId
    ) {
        return lmsSubModuleService.getLmsSubModulesIncludeCodelabs(subModuleId);
    }

    @McpTool(
            name = "get_codelab_details",
            description = """
                    Returns an accessible codelab's ID, name, description and permitted
                    parent submodules. Coaches may view any codelab. Students may view
                    only codelabs in their assigned course. Use get_my_course for
                    student discovery, or get_codelabs for coach discovery.
                    """
    )
    public CodelabDetailResponse getCodelabDetails(
            @McpToolParam(description = "ID of the codelab to retrieve.")
            Long codelabId
    ) {
        return lmsCodelabService.getCodelab(codelabId);
    }

    @McpTool(
            name = "get_my_course",
            description = """
                    Student-only. Returns the authenticated student's assigned course
                    with its modules, submodules and codelabs, including IDs and names.
                    Use this tool first for questions about the student's course, and
                    get_codelab_details for exercise content. No student or course ID
                    is required because the backend identifies the authenticated user.
                    """
    )
    public LmsCourseDetails getMyCourse() {
        return lmsCourseService.getCourseOfCurrentStudent();
    }
}
