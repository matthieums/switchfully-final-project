# MCP setup

The LMS exposes selected backend functionality through Model Context Protocol (MCP), using Spring AI and the existing Keycloak authentication. MCP tools run in the Spring Boot application alongside the REST API.

## Requirements

- Java 25 and the existing backend configuration (PostgreSQL and Keycloak).
- Node.js/npm for MCP Inspector.
- A valid student or coach Keycloak access token.

## Running locally

1. Start the LMS backend normally with its existing environment variables.
2. In a separate terminal, launch MCP Inspector:

   ```powershell
   npx @modelcontextprotocol/inspector
   ```

3. In Inspector, add a server with the name `lms-mcp-server`, transport `Streamable HTTP`, and URL `http://localhost:8080/mcp` (adjust the port if necessary).
4. Log in to the LMS with a test student or coach account. Obtain the access token from the `Authorization` header of a successful backend request in the browser's Network tab.
5. In Inspector's server settings, add an HTTP header named `Authorization` with value `Bearer YOUR_ACCESS_TOKEN`. Connect to the server.
6. List the tools and execute `hello_lms` (expected: `Hello from the LMS!`) and `who_am_i` (expected: your own username and roles).

Keycloak access tokens are short-lived. If a call fails with HTTP 401 or a dynamic registration error after connecting, disconnect, replace the header with a fresh access token, and reconnect. Do not commit access tokens, client secrets, or local `.env` files. Automatic OAuth login is not configured in this initial setup.

## Adding an MCP tool

Place tools in `backend/src/main/java/com/lms/lms/mcp/`, grouped by domain. A Spring `@Component` can contain one or more `@McpTool` methods with clear names, descriptions and parameter documentation. Each tool should call an existing service rather than duplicate business logic.


*Authorization is not automatic at the individual tool level. Enforce the same role and resource-level permissions as the corresponding REST functionality, using the authenticated user's identity. Keep existing REST guards until shared checks are verified. Test successful calls, forbidden calls, invalid input and user-specific access before shipping. The diagnostic tools are temporary and can be removed once development is complete.*

TO BE MORE CLEAR: 

## Securing MCP tools

MCP requests are authenticated using Keycloak. Individual operations
must also enforce the appropriate permissions.

### 1. Secure the existing service method

Add the authorization annotation to the existing service method.
The REST controller and business logic remain unchanged.

```java
@PreAuthorize("hasRole('COACH')")
public LmsSubModuleResponse createSubModule(
        long moduleId,
        LmsCreateSubModuleRequest request) {

    // Existing implementation
}
```

### 2. Create the MCP tool

The MCP tool calls the secured service method directly.

```java
@Component
public class SubModuleMcpTools {

    private final LmsModuleService moduleService;

    public SubModuleMcpTools(LmsModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @McpTool(
        name = "create_submodule",
        description = "Creates a submodule within a module"
    )
    public LmsSubModuleResponse createSubModule(
            long moduleId,
            String name) {

        return moduleService.createSubModule(
            moduleId,
            new LmsCreateSubModuleRequest(name)
        );
    }
}
```

### Expected behaviour

| Authenticated user | Result |
|--------------------|--------|
| Coach | Operation permitted |
| Student | AccessDeniedException |
| Unauthenticated user | HTTP 401 |

### Guidelines

- Reuse existing service methods.
- Apply the same authorization rules as the REST endpoints.
- Keep existing controller security in place.
- Reuse existing resource-level access checks and input validation.
- Do not duplicate business logic inside MCP tools.
- Test both permitted and forbidden operations.

The method signatures above are examples and should be adapted to
the existing service implementation.


### General rules for MCP  
- In the application.properties you can add a general rule the MCP always has to follow. That way you don't repeat yourself.

