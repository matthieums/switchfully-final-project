package com.lms.lms.mcp;


import com.lms.lms.service.LmsCodelabService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

@Component
public class CodelabMcpTools {

    LmsCodelabService lmsCodelabService;

    public CodelabMcpTools(LmsCodelabService lmsCodelabService) {
        this.lmsCodelabService = lmsCodelabService;
    }


    @McpTool(
            name = "create_codelab",
            description = "a coach creates a module"
    )
    public void createCodelab(){ }


    @McpTool(
            name = "update_codelab",
            description = "a coach creates a module"
    )
    public void updateCodelab(){ }





}
