package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsModuleCreateRequest;
import com.lms.lms.api.dto.LmsModuleResponse;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.LmsModuleRepository;
import com.lms.lms.repository.LmsSubModuleRepository;
import io.restassured.http.ContentType;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class LmsModuleControllerTest2 extends IntegrationTestBase  {

    @LocalServerPort
    private int port;

    @MockitoBean(name = "jwtDecoderByIssuerUri")
    private JwtDecoder jwtDecoder;

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Autowired
    private LmsModuleRepository moduleRepository;
    @Autowired
    private LmsCourseRepository courseRepository;
    @Autowired
    private LmsSubModuleRepository subModuleRepository;
    @Autowired
    private TransactionTemplate transactionTemplate;

    private final String keycloakId = UUID.randomUUID().toString();

    private String getTokenForRoleCoach(){
        return JwtTestToken.getToken(
                jwtDecoder,
                clientId,
                keycloakId,
                "coach@lms.com",
                "ROLE_COACH");
    }

    private String getTokenForRoleStudent(){
        return JwtTestToken.getToken(
                jwtDecoder,
                clientId,
                keycloakId,
                "coach@lms.com",
                "ROLE_STUDENT");
    }

    @Test
    void shouldCreateModule() {
        Long courseId = courseRepository.save(new LmsCourse("Java Course")).getId();
        String token = getTokenForRoleCoach();

        LmsModuleCreateRequest request = new LmsModuleCreateRequest("Java Fundamentals Module");

        LmsModuleResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/courses/{courseId}/modules", courseId)
                .then()
                .statusCode(201)
                .extract()
                .as(LmsModuleResponse.class);

        // The response reflects the request
        Assertions.assertThat(response.getId()).isNotNull();
        Assertions.assertThat(response.getName()).isEqualTo("Java Fundamentals Module");

        // The module is saved
        LmsModule module = moduleRepository.findById(response.getId()).orElseThrow();
        Assertions.assertThat(module.getName()).isEqualTo("Java Fundamentals Module");

        // The module is tied to the course (modules is a lazy collection, so read it in a transaction)
        Set<Long> moduleIdsOfCourse = transactionTemplate.execute(status ->
                courseRepository.findById(courseId).orElseThrow()
                        .getModules().stream()
                        .map(LmsModule::getId)
                        .collect(java.util.stream.Collectors.toSet()));
        Assertions.assertThat(moduleIdsOfCourse).containsExactly(response.getId());
    }

    @Test
    void givenStudentRole_shouldReturn403() {
        Long courseId = courseRepository.save(new LmsCourse("Java Course")).getId();
        String token = getTokenForRoleStudent();
        LmsModuleCreateRequest request = new LmsModuleCreateRequest("Java Fundamentals Module");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/courses/{courseId}/modules", courseId)
                .then()
                .statusCode(403);
    }

    @Test
    void givenNonExistingCourse_shouldReturn404() {
        String token = getTokenForRoleCoach();
        LmsModuleCreateRequest request = new LmsModuleCreateRequest("Java Fundamentals Module");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/courses/{courseId}/modules", 999)
                .then()
                .statusCode(404);
    }

    // ---------------------------------------------------------------------
    // Helpers for the tests below
    // ---------------------------------------------------------------------

    /** Creates a module without a course through POST /modules and returns its id. */
    private Long createModule(String name) {
        return given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .contentType(ContentType.JSON)
                .body(new LmsModuleCreateRequest(name))
                .when()
                .post("/modules")
                .then()
                .statusCode(201)
                .extract()
                .as(LmsModuleResponse.class)
                .getId();
    }

    /** Saves a sub-module straight in the database and returns its id. */
    private Long createSubModule(String name) {
        return subModuleRepository.save(new LmsSubModule(name)).getId();
    }

    // ---------------------------------------------------------------------
    // POST /modules
    // ---------------------------------------------------------------------

    @Test
    void shouldCreateModuleWithoutCourse() {
        LmsModuleResponse response = given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .contentType(ContentType.JSON)
                .body(new LmsModuleCreateRequest("Spring Boot Module"))
                .when()
                .post("/modules")
                .then()
                .statusCode(201)
                .extract()
                .as(LmsModuleResponse.class);

        Assertions.assertThat(response.getId()).isNotNull();
        Assertions.assertThat(response.getName()).isEqualTo("Spring Boot Module");

        LmsModule module = moduleRepository.findById(response.getId()).orElseThrow();
        Assertions.assertThat(module.getName()).isEqualTo("Spring Boot Module");
    }

    @Test
    void createModuleWithoutCourse_givenStudentRole_shouldReturn403() {
        given()
                .auth().oauth2(getTokenForRoleStudent())
                .port(port)
                .contentType(ContentType.JSON)
                .body(new LmsModuleCreateRequest("Spring Boot Module"))
                .when()
                .post("/modules")
                .then()
                .statusCode(403);
    }

    // ---------------------------------------------------------------------
    // GET /modules/{id}
    // ---------------------------------------------------------------------

    @Test
    void shouldGetModuleById() {
        Long moduleId = createModule("Angular Module");

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .get("/modules/{id}", moduleId)
                .then()
                .statusCode(200)
                .body("id", equalTo(moduleId.intValue()))
                .body("name", equalTo("Angular Module"));
    }

    @Test
    void getModuleById_givenNonExistingModule_shouldReturn404() {
        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .get("/modules/{id}", 999)
                .then()
                .statusCode(404);
    }

    @Test
    void getModuleById_givenStudentRole_shouldReturn403() {
        Long moduleId = createModule("Angular Module");

        given()
                .auth().oauth2(getTokenForRoleStudent())
                .port(port)
                .when()
                .get("/modules/{id}", moduleId)
                .then()
                .statusCode(403);
    }

    // ---------------------------------------------------------------------
    // GET /modules
    // ---------------------------------------------------------------------

    @Test
    void shouldGetAllModules() {
        Long firstId = createModule("First Module");
        Long secondId = createModule("Second Module");

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .get("/modules")
                .then()
                .statusCode(200)
                .body("id", hasItems(firstId.intValue(), secondId.intValue()))
                .body("name", hasItems("First Module", "Second Module"));
    }

    @Test
    void getAllModules_givenStudentRole_shouldReturn403() {
        given()
                .auth().oauth2(getTokenForRoleStudent())
                .port(port)
                .when()
                .get("/modules")
                .then()
                .statusCode(403);
    }

    // ---------------------------------------------------------------------
    // PUT /modules/{id}
    // ---------------------------------------------------------------------

    @Test
    void shouldUpdateModule() {
        Long moduleId = createModule("Old Name");

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "New Name"))
                .when()
                .put("/modules/{id}", moduleId)
                .then()
                .statusCode(200)
                .body("id", equalTo(moduleId.intValue()))
                .body("name", equalTo("New Name"));

        LmsModule module = moduleRepository.findById(moduleId).orElseThrow();
        Assertions.assertThat(module.getName()).isEqualTo("New Name");
    }

    @Test
    void updateModule_givenNonExistingModule_shouldReturn404() {
        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "New Name"))
                .when()
                .put("/modules/{id}", 999)
                .then()
                .statusCode(404);
    }

    @Test
    void updateModule_givenStudentRole_shouldReturn403() {
        Long moduleId = createModule("Old Name");

        given()
                .auth().oauth2(getTokenForRoleStudent())
                .port(port)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "New Name"))
                .when()
                .put("/modules/{id}", moduleId)
                .then()
                .statusCode(403);

        LmsModule module = moduleRepository.findById(moduleId).orElseThrow();
        Assertions.assertThat(module.getName()).isEqualTo("Old Name");
    }

    // ---------------------------------------------------------------------
    // PUT /modules/{moduleId}/submodules/{submoduleId}
    // ---------------------------------------------------------------------

    @Test
    void shouldAddSubModuleToModule() {
        Long moduleId = createModule("Angular Module");
        Long subModuleId = createSubModule("Signals");

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .put("/modules/{moduleId}/submodules/{submoduleId}", moduleId, subModuleId)
                .then()
                .statusCode(204);

        // The module now lists the sub-module
        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .get("/modules/{id}", moduleId)
                .then()
                .statusCode(200)
                .body("submodules.subModuleId", hasItem(subModuleId.intValue()));
    }

    @Test
    void addSubModule_givenNonExistingModule_shouldReturn404() {
        Long subModuleId = createSubModule("Signals");

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .put("/modules/{moduleId}/submodules/{submoduleId}", 999, subModuleId)
                .then()
                .statusCode(404);
    }

    @Test
    void addSubModule_givenNonExistingSubModule_shouldReturn404() {
        Long moduleId = createModule("Angular Module");

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .put("/modules/{moduleId}/submodules/{submoduleId}", moduleId, 999)
                .then()
                .statusCode(404);
    }

    @Test
    void addSubModule_givenStudentRole_shouldReturn403() {
        Long moduleId = createModule("Angular Module");
        Long subModuleId = createSubModule("Signals");

        given()
                .auth().oauth2(getTokenForRoleStudent())
                .port(port)
                .when()
                .put("/modules/{moduleId}/submodules/{submoduleId}", moduleId, subModuleId)
                .then()
                .statusCode(403);

        // The module still has no sub-module
        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .get("/modules/{id}", moduleId)
                .then()
                .statusCode(200)
                .body("submodules.subModuleId", not(hasItem(subModuleId.intValue())));
    }

    // ---------------------------------------------------------------------
    // DELETE /modules/{moduleId}/submodules/{submoduleId}
    // ---------------------------------------------------------------------

    /** Links a sub-module to a module through the API. */
    private void addSubModuleToModule(Long moduleId, Long subModuleId) {
        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .put("/modules/{moduleId}/submodules/{submoduleId}", moduleId, subModuleId)
                .then()
                .statusCode(204);
    }

    @Test
    void shouldRemoveSubModuleFromModule() {
        Long moduleId = createModule("Angular Module");
        Long subModuleId = createSubModule("Signals");
        addSubModuleToModule(moduleId, subModuleId);

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .delete("/modules/{moduleId}/submodules/{submoduleId}", moduleId, subModuleId)
                .then()
                .statusCode(204);

        // The module no longer lists the sub-module
        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .get("/modules/{id}", moduleId)
                .then()
                .statusCode(200)
                .body("submodules.subModuleId", not(hasItem(subModuleId.intValue())));

        // The sub-module itself is only unlinked, not deleted
        Assertions.assertThat(subModuleRepository.findById(subModuleId)).isPresent();
    }

    @Test
    void removeSubModule_givenNonExistingModule_shouldReturn404() {
        Long subModuleId = createSubModule("Signals");

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .delete("/modules/{moduleId}/submodules/{submoduleId}", 999, subModuleId)
                .then()
                .statusCode(404);
    }

    @Test
    void removeSubModule_givenNonExistingSubModule_shouldReturn404() {
        Long moduleId = createModule("Angular Module");

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .delete("/modules/{moduleId}/submodules/{submoduleId}", moduleId, 999)
                .then()
                .statusCode(404);
    }

    @Test
    void removeSubModule_givenStudentRole_shouldReturn403() {
        Long moduleId = createModule("Angular Module");
        Long subModuleId = createSubModule("Signals");
        addSubModuleToModule(moduleId, subModuleId);

        given()
                .auth().oauth2(getTokenForRoleStudent())
                .port(port)
                .when()
                .delete("/modules/{moduleId}/submodules/{submoduleId}", moduleId, subModuleId)
                .then()
                .statusCode(403);

        // The sub-module is still linked
        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .get("/modules/{id}", moduleId)
                .then()
                .statusCode(200)
                .body("submodules.subModuleId", hasItem(subModuleId.intValue()));
    }
}