package com.lms.lms.api.controller;

import com.lms.lms.api.dto.ListOverviewLmsSubModulesResponse;
import com.lms.lms.api.dto.LmsSubModuleIncludeCodelabsResponse;
import com.lms.lms.api.dto.OverviewLmsSubModuleResponse;
import com.lms.lms.api.dto.UpdateLmsSubModuleRequest;
import com.lms.lms.api.dto.UpdatedLmsSubModuleResponse;
import com.lms.lms.domain.*;
import com.lms.lms.mapper.LmsCodelabMapper;
import com.lms.lms.repository.*;
import io.restassured.http.ContentType;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class LmsSubModuleControllerTest extends IntegrationTestBase  {

    @LocalServerPort
    private int port;

    @MockitoBean(name = "jwtDecoderByIssuerUri")
    private JwtDecoder jwtDecoder;

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Autowired
    private LmsSubModuleRepository subModuleRepository;

    @Autowired
    private LmsModuleRepository moduleRepository;

    @Autowired
    private LmsCourseRepository courseRepository;

    @Autowired
    private LmsClassRepository classRepository;

    @Autowired
    private LmsStudentRepository studentRepository;

    @Autowired
    private JdbcTemplate jdbc;

    private final List<Long> moduleIds = new ArrayList<>();
    private final String keycloakId = UUID.randomUUID().toString();
    private final List<Long> subModuleIds = new ArrayList<>();

    private String getTokenForRole(String role) {
        return JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "tester@lms.com", role);
    }

    private LmsSubModule persistSubModule(String name) {
        LmsSubModule subModule = new LmsSubModule();
        subModule.setName(name);
        subModule = subModuleRepository.save(subModule);
        subModuleIds.add(subModule.getId());
        return subModule;
    }

    private LmsModule persistModule(String name, LmsSubModule... subModules) {
        LmsModule module = moduleRepository.save(new LmsModule(name));
        moduleIds.add(module.getId());

        for (LmsSubModule subModule : subModules) {
            jdbc.update("insert into lms.lms_module_sub_modules (module_id, sub_module_id) values (?, ?)",
                    module.getId(), subModule.getId());
        }

        return module;
    }

    private void grantStudentAccessToModule(LmsModule module) {
        LmsCourse course = new LmsCourse("Test Course");
        course.addModule(module);
        course = courseRepository.save(course);

        LmsClass lmsClass = classRepository.save(
                new LmsClass("Test Class", course));

        LmsUser user = new LmsUser(
                keycloakId,
                "Test",
                "Student",
                "Test Student",
                "tester@lms.com");

        LmsStudent student = new LmsStudent(user);
        student.setLmsClass(lmsClass);

        studentRepository.save(student);
    }

    @AfterEach
    void cleanUp() {
        // Courses must be deleted before modules (they reference them). JUnit runs the
        // base class @AfterEach only after this one, so the call is needed here.
        super.cleanDatabase();
        // Remove join-table rows before deleting the modules and submodules.
        for (Long id : moduleIds) {
            jdbc.update("delete from lms.lms_module_sub_modules where module_id = ?", id);
            moduleRepository.deleteById(id);
        }
        for (Long id : subModuleIds) {
            jdbc.update("delete from lms.lms_sub_module_codelabs where sub_module_id = ?", id);
            subModuleRepository.deleteById(id);
        }
        // IntegrationTestBase does not delete codelabs, so remove the ones created here.
        for (Long id : codelabIds) {
            jdbc.update("delete from lms.lms_sub_module_codelabs where codelab_id = ?", id);
            codelabRepository.deleteById(id);
        }
    }

    @Test
    void givenExistingSubModule_whenUpdatingName_thenReturnsUpdatedNameAndPersistsChanges() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        String token = getTokenForRole("ROLE_COACH");
        UpdateLmsSubModuleRequest request = new UpdateLmsSubModuleRequest("Advanced Inheritance");

        UpdatedLmsSubModuleResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/submodules/{subModuleId}", subModule.getId())
                .then()
                .statusCode(200)
                .extract()
                .as(UpdatedLmsSubModuleResponse.class);

        Assertions.assertThat(response.oldName()).isEqualTo("Inheritance");
        Assertions.assertThat(response.updatedName()).isEqualTo("Advanced Inheritance");

        LmsSubModule updatedSubModule = subModuleRepository.findById(subModule.getId()).orElseThrow();
        Assertions.assertThat(updatedSubModule.getName()).isEqualTo("Advanced Inheritance");
    }

    @Test
    void givenNonExistingSubModule_whenUpdatingName_thenReturns404() {
        String token = getTokenForRole("ROLE_COACH");
        UpdateLmsSubModuleRequest request = new UpdateLmsSubModuleRequest("Inheritance");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/submodules/{subModuleId}", Long.MAX_VALUE)
                .then()
                .statusCode(404);
    }

    @Test
    void givenBlankName_whenUpdatingSubModule_thenReturns400() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        String token = getTokenForRole("ROLE_COACH");
        UpdateLmsSubModuleRequest request = new UpdateLmsSubModuleRequest("   ");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/submodules/{subModuleId}", subModule.getId())
                .then()
                .statusCode(400);

        LmsSubModule unchangedSubModule = subModuleRepository.findById(subModule.getId()).orElseThrow();
        Assertions.assertThat(unchangedSubModule.getName()).isEqualTo("Inheritance");
    }

    @Test
    void givenMissingName_whenUpdatingSubModule_thenReturns400() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body("{}")
                .when()
                .put("/submodules/{subModuleId}", subModule.getId())
                .then()
                .statusCode(400);
    }

    @Test
    void givenStudentRole_whenUpdatingSubModule_thenReturns403() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        String token = getTokenForRole("ROLE_STUDENT");
        UpdateLmsSubModuleRequest request = new UpdateLmsSubModuleRequest("Advanced Inheritance");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/submodules/{subModuleId}", subModule.getId())
                .then()
                .statusCode(403);

        LmsSubModule unchangedSubModule = subModuleRepository.findById(subModule.getId()).orElseThrow();
        Assertions.assertThat(unchangedSubModule.getName()).isEqualTo("Inheritance");
    }

    @Test
    void givenNoToken_whenUpdatingSubModule_thenReturns401() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        UpdateLmsSubModuleRequest request = new UpdateLmsSubModuleRequest("Advanced Inheritance");

        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/submodules/{subModuleId}", subModule.getId())
                .then()
                .statusCode(401);
    }

    @Test
    void givenStudentRole_whenFetchingOverview_thenReturnsOnlySubModulesOfRequestedModule() {
        LmsSubModule firstSubModule = persistSubModule("Inheritance");
        LmsSubModule secondSubModule = persistSubModule("Polymorphism");
        LmsSubModule unrelatedSubModule = persistSubModule("SQL Joins");
        LmsModule module = persistModule("Java Fundamentals", firstSubModule, secondSubModule);
        persistModule("SQL", unrelatedSubModule);
        grantStudentAccessToModule(module);
        String token = getTokenForRole("ROLE_STUDENT");

        ListOverviewLmsSubModulesResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .redirects().follow(false)
                .when()
                .get("/modules/{moduleId}/submodules", module.getId())
                .then()
                .statusCode(200)
                .extract()
                .as(ListOverviewLmsSubModulesResponse.class);

        Assertions.assertThat(response.subModules()).containsExactlyInAnyOrder(
                new OverviewLmsSubModuleResponse(firstSubModule.getId(), "Inheritance"),
                new OverviewLmsSubModuleResponse(secondSubModule.getId(), "Polymorphism"));
    }

    @Test
    void givenModuleWithoutSubModules_whenFetchingOverview_thenReturnsEmptyList() {
        LmsModule emptyModule = persistModule("Empty module");
        persistModule("Other module", persistSubModule("Inheritance"));
        grantStudentAccessToModule(emptyModule);
        String token = getTokenForRole("ROLE_STUDENT");

        ListOverviewLmsSubModulesResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/modules/{moduleId}/submodules", emptyModule.getId())
                .then()
                .statusCode(200)
                .extract()
                .as(ListOverviewLmsSubModulesResponse.class);

        Assertions.assertThat(response.subModules()).isEmpty();
    }

    @Test
    void givenNonExistingModule_whenFetchingOverview_thenReturns403() {
        // The access check runs before the module lookup, so a module the student
        // has no access to (including one that does not exist) gives 403, not 404.
        String token = getTokenForRole("ROLE_STUDENT");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/modules/{moduleId}/submodules", Long.MAX_VALUE)
                .then()
                .statusCode(403);
    }

    @Test
    void givenCoachRole_whenFetchingOverview_thenReturns403() {
        LmsModule module = persistModule("Java Fundamentals");
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/modules/{moduleId}/submodules", module.getId())
                .then()
                .statusCode(403);
    }

    @Test
    void givenNoToken_whenFetchingOverview_thenReturns401() {
        LmsModule module = persistModule("Java Fundamentals");

        given()
                .port(port)
                .when()
                .get("/modules/{moduleId}/submodules", module.getId())
                .then()
                .statusCode(401);
    }

    // ---------------------------------------------------------------------
    // Helpers for the tests below
    // ---------------------------------------------------------------------

    /**
     * Finds the sub-module just created through the API by its name, and registers it for clean-up.
     * Other test classes leave sub-modules behind, so take the newest one (highest id) with that name.
     */
    private Long idOfSubModuleNamed(String name) {
        Long id = subModuleRepository.findAll().stream()
                .filter(s -> name.equals(s.getName()))
                .map(LmsSubModule::getId)
                .max(Long::compare)
                .orElseThrow();
        subModuleIds.add(id);
        return id;
    }

    private boolean isLinked(Long moduleId, Long subModuleId) {
        Integer count = jdbc.queryForObject(
                "select count(*) from lms.lms_module_sub_modules where module_id = ? and sub_module_id = ?",
                Integer.class, moduleId, subModuleId);
        return count != null && count > 0;
    }

    // ---------------------------------------------------------------------
    // POST /modules/{moduleId}/submodules
    // ---------------------------------------------------------------------

    @Test
    void givenCoachRole_whenCreatingSubModuleInModule_thenCreatesAndLinksIt() {
        LmsModule module = persistModule("Java Fundamentals");
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Encapsulation"))
                .when()
                .post("/modules/{moduleId}/submodules", module.getId())
                .then()
                .statusCode(201)
                .body("name", equalTo("Encapsulation"));

        Long subModuleId = idOfSubModuleNamed("Encapsulation");
        Assertions.assertThat(isLinked(module.getId(), subModuleId)).isTrue();
    }

    @Test
    void givenNonExistingModule_whenCreatingSubModuleInModule_thenReturns404() {
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Encapsulation"))
                .when()
                .post("/modules/{moduleId}/submodules", Long.MAX_VALUE)
                .then()
                .statusCode(404);
    }

    @Test
    void givenBlankName_whenCreatingSubModuleInModule_thenReturns400() {
        LmsModule module = persistModule("Java Fundamentals");
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "   "))
                .when()
                .post("/modules/{moduleId}/submodules", module.getId())
                .then()
                .statusCode(400);
    }

    @Test
    void givenStudentRole_whenCreatingSubModuleInModule_thenReturns403() {
        LmsModule module = persistModule("Java Fundamentals");
        String token = getTokenForRole("ROLE_STUDENT");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Encapsulation"))
                .when()
                .post("/modules/{moduleId}/submodules", module.getId())
                .then()
                .statusCode(403);
    }

    // ---------------------------------------------------------------------
    // POST /submodules
    // ---------------------------------------------------------------------

    @Test
    void givenCoachRole_whenCreatingStandaloneSubModule_thenCreatesIt() {
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Generics"))
                .when()
                .post("/submodules")
                .then()
                .statusCode(201)
                .body("name", equalTo("Generics"));

        Long subModuleId = idOfSubModuleNamed("Generics");
        LmsSubModule saved = subModuleRepository.findById(subModuleId).orElseThrow();
        Assertions.assertThat(saved.getName()).isEqualTo("Generics");
    }

    @Test
    void givenBlankName_whenCreatingStandaloneSubModule_thenReturns400() {
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "   "))
                .when()
                .post("/submodules")
                .then()
                .statusCode(400);
    }

    @Test
    void givenStudentRole_whenCreatingStandaloneSubModule_thenReturns403() {
        String token = getTokenForRole("ROLE_STUDENT");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Generics"))
                .when()
                .post("/submodules")
                .then()
                .statusCode(403);
    }

    @Test
    void givenNoToken_whenCreatingStandaloneSubModule_thenReturns401() {
        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Generics"))
                .when()
                .post("/submodules")
                .then()
                .statusCode(401);
    }

    // ---------------------------------------------------------------------
    // GET /submodules/{submoduleId}
    // ---------------------------------------------------------------------

    @Test
    void givenCoachRole_whenFetchingSubModule_thenReturnsIt() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/submodules/{submoduleId}", subModule.getId())
                .then()
                .statusCode(200)
                .body("name", equalTo("Inheritance"));
    }

    @Test
    void givenNonExistingSubModule_whenFetchingSubModule_thenReturns404() {
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/submodules/{submoduleId}", Long.MAX_VALUE)
                .then()
                .statusCode(404);
    }

    @Test
    void givenStudentRole_whenFetchingSubModule_thenReturns403() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        String token = getTokenForRole("ROLE_STUDENT");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/submodules/{submoduleId}", subModule.getId())
                .then()
                .statusCode(403);
    }

    // ---------------------------------------------------------------------
    // GET /submodules
    // ---------------------------------------------------------------------

    @Test
    void givenCoachRole_whenFetchingAllSubModules_thenReturnsThem() {
        LmsSubModule first = persistSubModule("Inheritance");
        LmsSubModule second = persistSubModule("Polymorphism");
        String token = getTokenForRole("ROLE_COACH");

        ListOverviewLmsSubModulesResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/submodules")
                .then()
                .statusCode(200)
                .extract()
                .as(ListOverviewLmsSubModulesResponse.class);

        Assertions.assertThat(response.subModules()).contains(
                new OverviewLmsSubModuleResponse(first.getId(), "Inheritance"),
                new OverviewLmsSubModuleResponse(second.getId(), "Polymorphism"));
    }

    @Test
    void givenStudentRole_whenFetchingAllSubModules_thenReturns200() {
        String token = getTokenForRole("ROLE_STUDENT");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/submodules")
                .then()
                .statusCode(200);
    }

    @Test
    void givenNoToken_whenFetchingAllSubModules_thenReturns401() {
        given()
                .port(port)
                .when()
                .get("/submodules")
                .then()
                .statusCode(401);
    }

    // ---------------------------------------------------------------------
    // Codelab links: setup, helpers and clean-up for the tests below
    // ---------------------------------------------------------------------

    @Autowired
    private LmsCodelabRepository codelabRepository;

    private final List<Long> codelabIds = new ArrayList<>();

    private LmsCodelab persistCodelab(String name) {
        LmsCodelab codelab = codelabRepository.save(new LmsCodelab(name, "Description of " + name));
        codelabIds.add(codelab.getId());
        return codelab;
    }

    private void linkCodelab(LmsSubModule subModule, LmsCodelab codelab) {
        jdbc.update("insert into lms.lms_sub_module_codelabs (sub_module_id, codelab_id) values (?, ?)",
                subModule.getId(), codelab.getId());
    }

    private int codelabLinkCount(Long subModuleId, Long codelabId) {
        Integer count = jdbc.queryForObject(
                "select count(*) from lms.lms_sub_module_codelabs where sub_module_id = ? and codelab_id = ?",
                Integer.class, subModuleId, codelabId);
        return count == null ? 0 : count;
    }

    // ---------------------------------------------------------------------
    // GET /submodules/{submoduleId} with codelabs
    // ---------------------------------------------------------------------

    @Test
    void givenSubModuleWithCodelabs_whenFetchingSubModule_thenReturnsItsCodelabs() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        LmsCodelab first = persistCodelab("Extending classes");
        LmsCodelab second = persistCodelab("Abstract classes");
        persistCodelab("Unrelated codelab");
        linkCodelab(subModule, first);
        linkCodelab(subModule, second);
        String token = getTokenForRole("ROLE_COACH");

        LmsSubModuleIncludeCodelabsResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/submodules/{submoduleId}", subModule.getId())
                .then()
                .statusCode(200)
                .extract()
                .as(LmsSubModuleIncludeCodelabsResponse.class);

        Assertions.assertThat(response.subModuleId()).isEqualTo(subModule.getId());
        Assertions.assertThat(response.name()).isEqualTo("Inheritance");
        Assertions.assertThat(response.codelabs()).containsExactlyInAnyOrder(
                LmsCodelabMapper.toResponse(first),
                LmsCodelabMapper.toResponse(second));
    }

    // ---------------------------------------------------------------------
    // PUT /submodules/{submoduleId}/codelabs/{codelabId}
    // ---------------------------------------------------------------------

    @Test
    void givenCoachRole_whenAddingCodelabToSubModule_thenLinksIt() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        LmsCodelab codelab = persistCodelab("Extending classes");
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .put("/submodules/{submoduleId}/codelabs/{codelabId}", subModule.getId(), codelab.getId())
                .then()
                .statusCode(204);

        Assertions.assertThat(codelabLinkCount(subModule.getId(), codelab.getId())).isEqualTo(1);
    }

    @Test
    void givenAlreadyLinkedCodelab_whenAddingItAgain_thenReturns204WithoutDuplicate() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        LmsCodelab codelab = persistCodelab("Extending classes");
        linkCodelab(subModule, codelab);
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .put("/submodules/{submoduleId}/codelabs/{codelabId}", subModule.getId(), codelab.getId())
                .then()
                .statusCode(204);

        Assertions.assertThat(codelabLinkCount(subModule.getId(), codelab.getId())).isEqualTo(1);
    }

    @Test
    void givenNonExistingSubModule_whenAddingCodelab_thenReturns404() {
        LmsCodelab codelab = persistCodelab("Extending classes");
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .put("/submodules/{submoduleId}/codelabs/{codelabId}", Long.MAX_VALUE, codelab.getId())
                .then()
                .statusCode(404);
    }

    @Test
    void givenNonExistingCodelab_whenAddingCodelab_thenReturns404() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .put("/submodules/{submoduleId}/codelabs/{codelabId}", subModule.getId(), Long.MAX_VALUE)
                .then()
                .statusCode(404);
    }

    @Test
    void givenStudentRole_whenAddingCodelab_thenReturns403AndDoesNotLink() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        LmsCodelab codelab = persistCodelab("Extending classes");
        String token = getTokenForRole("ROLE_STUDENT");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .put("/submodules/{submoduleId}/codelabs/{codelabId}", subModule.getId(), codelab.getId())
                .then()
                .statusCode(403);

        Assertions.assertThat(codelabLinkCount(subModule.getId(), codelab.getId())).isZero();
    }

    @Test
    void givenNoToken_whenAddingCodelab_thenReturns401() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        LmsCodelab codelab = persistCodelab("Extending classes");

        given()
                .port(port)
                .when()
                .put("/submodules/{submoduleId}/codelabs/{codelabId}", subModule.getId(), codelab.getId())
                .then()
                .statusCode(401);
    }

    // ---------------------------------------------------------------------
    // DELETE /submodules/{submoduleId}/codelabs/{codelabId}
    // ---------------------------------------------------------------------

    @Test
    void givenCoachRole_whenRemovingCodelabFromSubModule_thenUnlinksOnlyThatCodelab() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        LmsCodelab toRemove = persistCodelab("Extending classes");
        LmsCodelab toKeep = persistCodelab("Abstract classes");
        linkCodelab(subModule, toRemove);
        linkCodelab(subModule, toKeep);
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .delete("/submodules/{submoduleId}/codelabs/{codelabId}", subModule.getId(), toRemove.getId())
                .then()
                .statusCode(204);

        Assertions.assertThat(codelabLinkCount(subModule.getId(), toRemove.getId())).isZero();
        Assertions.assertThat(codelabLinkCount(subModule.getId(), toKeep.getId())).isEqualTo(1);
        Assertions.assertThat(codelabRepository.existsById(toRemove.getId())).isTrue();
    }

    @Test
    void givenCodelabNotLinked_whenRemovingCodelab_thenReturns204() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        LmsCodelab codelab = persistCodelab("Extending classes");
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .delete("/submodules/{submoduleId}/codelabs/{codelabId}", subModule.getId(), codelab.getId())
                .then()
                .statusCode(204);

        Assertions.assertThat(codelabLinkCount(subModule.getId(), codelab.getId())).isZero();
    }

    @Test
    void givenNonExistingSubModule_whenRemovingCodelab_thenReturns404() {
        LmsCodelab codelab = persistCodelab("Extending classes");
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .delete("/submodules/{submoduleId}/codelabs/{codelabId}", Long.MAX_VALUE, codelab.getId())
                .then()
                .statusCode(404);
    }

    @Test
    void givenNonExistingCodelab_whenRemovingCodelab_thenReturns404() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .delete("/submodules/{submoduleId}/codelabs/{codelabId}", subModule.getId(), Long.MAX_VALUE)
                .then()
                .statusCode(404);
    }

    @Test
    void givenStudentRole_whenRemovingCodelab_thenReturns403AndKeepsLink() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        LmsCodelab codelab = persistCodelab("Extending classes");
        linkCodelab(subModule, codelab);
        String token = getTokenForRole("ROLE_STUDENT");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .delete("/submodules/{submoduleId}/codelabs/{codelabId}", subModule.getId(), codelab.getId())
                .then()
                .statusCode(403);

        Assertions.assertThat(codelabLinkCount(subModule.getId(), codelab.getId())).isEqualTo(1);
    }

    @Test
    void givenNoToken_whenRemovingCodelab_thenReturns401() {
        LmsSubModule subModule = persistSubModule("Inheritance");
        LmsCodelab codelab = persistCodelab("Extending classes");

        given()
                .port(port)
                .when()
                .delete("/submodules/{submoduleId}/codelabs/{codelabId}", subModule.getId(), codelab.getId())
                .then()
                .statusCode(401);
    }
}