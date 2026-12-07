package com.lms.lms.api.controller;

import com.lms.lms.api.dto.ListOverviewLmsSubModulesResponse;
import com.lms.lms.api.dto.OverviewLmsSubModuleResponse;
import com.lms.lms.api.dto.UpdateLmsSubModuleRequest;
import com.lms.lms.api.dto.UpdatedLmsSubModuleResponse;
import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.repository.LmsSubModuleRepository;
import io.restassured.http.ContentType;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static io.restassured.RestAssured.given;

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

    @AfterEach
    void cleanUp() {
        for (Long id : subModuleIds) {
            subModuleRepository.deleteById(id);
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
    void givenStudentRole_whenFetchingOverview_thenReturnsSubModules() {
        LmsSubModule firstSubModule = persistSubModule("Inheritance");
        LmsSubModule secondSubModule = persistSubModule("Polymorphism");
        String token = getTokenForRole("ROLE_STUDENT");

        ListOverviewLmsSubModulesResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .redirects().follow(false)
                .when()
                .get("/submodules/overview")
                .then()
                .statusCode(200)
                .extract()
                .as(ListOverviewLmsSubModulesResponse.class);

        Assertions.assertThat(response.subModules()).contains(
                new OverviewLmsSubModuleResponse(firstSubModule.getId(), "Inheritance"),
                new OverviewLmsSubModuleResponse(secondSubModule.getId(), "Polymorphism"));
    }

    @Test
    void givenCoachRole_whenFetchingOverview_thenReturns403() {
        String token = getTokenForRole("ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/submodules/overview")
                .then()
                .statusCode(403);
    }

    @Test
    void givenNoToken_whenFetchingOverview_thenReturns401() {
        given()
                .port(port)
                .when()
                .get("/submodules/overview")
                .then()
                .statusCode(401);
    }
}
