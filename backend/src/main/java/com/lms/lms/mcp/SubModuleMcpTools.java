package com.lms.lms.mcp;

import com.lms.lms.api.dto.LmsCreateSubModuleRequest;
import com.lms.lms.api.dto.LmsSubModuleResponse;
import com.lms.lms.api.dto.LmsSubModuleSummaryResponse;
import com.lms.lms.service.LmsModuleService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SubModuleMcpTools {

    private final LmsModuleService lmsModuleService;

    public SubModuleMcpTools(LmsModuleService lmsModuleService) {
        this.lmsModuleService = lmsModuleService;
    }

    @McpTool(
            name = "create_sub_module",
            description = "a coach creates a submodule with or without a parent module." +
                    "If the user has not specified wheter they want a parent module," +
                    "ask them before executing."
    )
    public LmsSubModuleResponse createSubModule(
            @McpToolParam(description = "Parent module ID. Omit for a standalone submodule", required = false)
            Long moduleId,
            LmsCreateSubModuleRequest request) {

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
            description = "a coach creates a module"
    )
    public void updateSubModule(){ }



}
