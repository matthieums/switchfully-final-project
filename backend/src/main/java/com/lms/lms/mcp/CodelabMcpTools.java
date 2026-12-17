package com.lms.lms.mcp;


import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabCreatedResponse;
import com.lms.lms.api.dto.CodelabDetailResponse;
import com.lms.lms.api.dto.CodelabUpdateRequest;
import com.lms.lms.service.LmsCodelabService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class CodelabMcpTools {

    LmsCodelabService lmsCodelabService;

    public CodelabMcpTools(LmsCodelabService lmsCodelabService) {
        this.lmsCodelabService = lmsCodelabService;
    }


    @McpTool(
            name = "create_codelab",
            description = """
                    Creates a new codelab (a hands-on coding exercise) in the LMS.
                    Returns the created codelab including its generated ID.
                    Only coaches are allowed to do this."""
    )
    public CodelabCreatedResponse createCodelab(
            @McpToolParam(description = "The codelab to create: a name (max 100 characters) and an optional description.", required = true)
            CodelabCreateRequest request
    ){
        return lmsCodelabService.createCodelab(request);
    }


    @McpTool(
            name = "update_codelab",
            description = """
                    Updates an existing codelab by its ID. This is a FULL replacement:
                    name, description and the list of sub-module IDs are all overwritten.
                    To keep the current sub-modules, pass their IDs again.
                    Only coaches are allowed to do this.""")
    public CodelabDetailResponse updateCodelab(
            @McpToolParam(description = "ID of the codelab to update.", required = true)
            Long codelabId,
            @McpToolParam(description = "The new values for the codelab.", required = true)
            CodelabUpdateRequest request) {
        return lmsCodelabService.update(codelabId, request);
    }
}
