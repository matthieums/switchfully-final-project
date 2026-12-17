package com.lms.lms.mcp;

import com.lms.lms.api.dto.*;
import com.lms.lms.service.LmsModuleService;
import com.lms.lms.service.LmsSubModuleService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class SubModuleMcpTools {

    private final LmsModuleService lmsModuleService;
    private final LmsSubModuleService lmsSubModuleService;

    public SubModuleMcpTools(
            LmsModuleService lmsModuleService,
            LmsSubModuleService lmsSubModuleService
    ) {
        this.lmsModuleService = lmsModuleService;
        this.lmsSubModuleService = lmsSubModuleService;
    }

    @McpTool(
            name = "create_sub_module",
            description = """
                    Coach-only. Creates a submodule with or without a parent module.
                    If the user has not specified whether they want a parent module,
                    ask them before executing.
                    Use get_all_modules to find the parent module ID.
                    """
    )
    public LmsSubModuleResponse createSubModule(
            @McpToolParam(
                    description = "Parent module ID. Omit for a standalone submodule",
                    required = false
            )
            Long moduleId,
            LmsCreateSubModuleRequest request
    ) {
        if (moduleId == null) {
            var summary = lmsModuleService.createSubModule(request);

            return new LmsSubModuleResponse(
                    summary.subModuleId(),
                    null,
                    summary.name()
            );
        }

        return lmsModuleService.createSubModule(moduleId, request);
    }

    @McpTool(
            name = "update_sub_module",
            description = """
                    Coach-only. Renames an existing submodule.
                    Use get_sub_modules to find its ID if necessary.
                    Ask for clarification if multiple submodules match
                    or if the new name is missing.
                    """
    )
    public UpdatedLmsSubModuleResponse updateSubModule(
            Long subModuleId,
            UpdateLmsSubModuleRequest request
    ) {
        return lmsSubModuleService.updateSubModule(
                subModuleId,
                request
        );
    }

    @McpTool(
            name = "add_codelab",
            description = """
                    Coach-only. Adds an existing codelab to an existing submodule.
                    Use get_sub_modules and get_codelabs to find their IDs.
                    Ask for clarification if multiple results match.
                    This does not create a new codelab.
                    """
    )
    public String addCodelab(
            Long subModuleId,
            Long codelabId
    ) {
        lmsSubModuleService.addCodelab(subModuleId, codelabId);

        return "Codelab " + codelabId
                + " successfully added to submodule " + subModuleId;
    }
}