package com.lms.lms.mcp;

import com.lms.lms.api.dto.*;
import com.lms.lms.mapper.LmsModuleMapper;
import com.lms.lms.service.LmsModuleService;
import jakarta.validation.Valid;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Component
public class ModuleMcpTools {

    private final LmsModuleService lmsModuleService;
    private final LmsModuleMapper lmsModuleMapper;


    public ModuleMcpTools(LmsModuleService lmsModuleService, LmsModuleMapper lmsModuleMapper) {
        this.lmsModuleService = lmsModuleService;
        this.lmsModuleMapper = lmsModuleMapper;
    }

    @McpTool(
            name = "create_module",
            description = "a coach creates a module with or without a parent course." +
                    "If the user has not specified whether they want a parent course," +
                    "ask them before executing."
    )
    public LmsModuleResponse createModule(
            @McpToolParam(description = "Parent course ID. Omit for a standalone module", required = false)
            Long courseId,
            LmsModuleCreateRequest request) {

        if (courseId == null) {
            return lmsModuleService.createModule(request);
        }

        return lmsModuleService.createModule(courseId, request);

    }


    @McpTool(
            name = "update_module",
            description = """
        Updates an existing module using its ID.
        If only the current module name is provided,
        use get_all_modules to find its ID first.
        Ask for clarification if multiple modules match.
        """
    )
    public LmsModuleResponse updateModule(
            Long id,
            LmsModuleUpdateRequest request
    ) {
        return lmsModuleMapper.toResponse(
                lmsModuleService.update(id, request)
        );
    }

    @McpTool(
            name = "add_sub_module",
            description = """
                Coach-only. Adds an existing submodule to an existing module.
                Use get_all_modules and get_sub_modules to find their IDs.
                Ask for clarification if multiple results match.
                This does not create a new submodule.
                """
    )
    public String addSubModule(
            Long moduleId,
            Long subModuleId
    ) {
        lmsModuleService.addModule(moduleId, subModuleId);

        return "Submodule " + subModuleId
                + " successfully added to module " + moduleId;
    }

}
