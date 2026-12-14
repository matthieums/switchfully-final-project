package com.lms.lms.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class TestMcpTools {

    @McpTool(
            name = "hello_lms",
            description = "Tests whether the LMS MCP server is working"
    )
    public String helloLms() {
        return "Hello from the LMS!";
    }

    @McpTool(
            name = "who_am_i",
            description = "Returns the authenticated user's name and roles"
    )
    public String whoAmI() {
        var auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            return "No authenticated user found";
        }

        return auth.getName() + " - " + auth.getAuthorities();
    }

}