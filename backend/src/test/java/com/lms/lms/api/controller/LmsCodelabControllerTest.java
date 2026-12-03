package com.lms.lms.api.controller;

import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabCreatedResponse;
import com.lms.lms.api.dto.CodelabUpdateRequest;
import com.lms.lms.api.dto.CodelabUpdatedResponse;
import com.lms.lms.api.dto.LmsSubModuleSummaryResponse;
import com.lms.lms.domain.*;
import com.lms.lms.repository.*;
import com.lms.lms.service.LmsCoachService;
import io.restassured.http.ContentType;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Set;
import java.util.UUID;

import static io.restassured.RestAssured.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class LmsCodelabControllerTest {
    @LocalServerPort
    private int port;

    @MockitoBean(name = "jwtDecoderByIssuerUri")
    private JwtDecoder jwtDecoder;

    @Value("${petinder.keycloak.client-id}")
    private String clientId;

    @Autowired
    private LmsCodelabRepository codelabRepository;

    @Autowired
    private LmsSubModuleRepository subModuleRepository;

    @Autowired
    private LmsCoachService coachService;

    private String keycloakId;

    @BeforeEach
    void setup() {
        keycloakId = UUID.randomUUID().toString();

        LmsUser user = new LmsUser();
        user.setKeycloakId(keycloakId);
        user.setFirstname("Alice");
        user.setLastname("Smith");
        user.setDisplayName("Alice");
        user.setEmail("alice-" + UUID.randomUUID() + "@test.com");
        LmsCoach coach = new LmsCoach();
        coach.setLmsUsers(user);
        coachService.addCoach(coach);
    }

    @Test
    void shouldRejectForStudent() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_STUDENT");
        CodelabCreateRequest request = new CodelabCreateRequest("Test codelab", "a codelab for testing");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/codelabs")
                .then()
                .statusCode(403);
    }

    @Test
    void shouldCreateCodelab() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_COACH");
        CodelabCreateRequest request = new CodelabCreateRequest("Test codelab", "a codelab for testing");

        CodelabCreatedResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/codelabs")
                .then()
                .statusCode(201)
                .extract()
                .as(CodelabCreatedResponse.class);

        LmsCodelab lmsCodelab = codelabRepository.findById(response.id()).orElseThrow();
        Assertions.assertThat(lmsCodelab.getName()).isEqualTo(response.name());
        Assertions.assertThat(lmsCodelab.getName()).isEqualTo("Test codelab");
    }

    @Test
    void shouldUpdateCodelab() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_COACH");

        // 1. Arrange: Maak submodules en een bestaande codelab aan in de database
        LmsSubModule subModule1 = subModuleRepository.save(createSubModule("Submodule 1"));
        LmsSubModule subModule2 = subModuleRepository.save(createSubModule("Submodule 2"));
        LmsSubModule subModule3 = subModuleRepository.save(createSubModule("Submodule 3"));

        LmsCodelab existingCodelab = new LmsCodelab("Oude naam", "Oude beschrijving");
        existingCodelab.addSubModule(subModule1);
        existingCodelab = codelabRepository.save(existingCodelab);

        // We vervangen subModule1 door subModule2 en subModule3
        CodelabUpdateRequest updateRequest = new CodelabUpdateRequest(
                "Nieuwe naam",
                "Nieuwe beschrijving",
                Set.of(subModule2.getId(), subModule3.getId())
        );

        // 2. Act: Voer het PUT-request uit
        CodelabUpdatedResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/codelabs/{id}", existingCodelab.getId())
                .then()
                .statusCode(200)
                .extract()
                .as(CodelabUpdatedResponse.class);

        // 3. Assert: Controleer zowel de HTTP-response als de database
        Assertions.assertThat(response.id()).isEqualTo(existingCodelab.getId());
        Assertions.assertThat(response.name()).isEqualTo("Nieuwe naam");
        Assertions.assertThat(response.description()).isEqualTo("Nieuwe beschrijving");
        Assertions.assertThat(response.subModules())
                .extracting(LmsSubModuleSummaryResponse::subModuleId)
                .containsExactlyInAnyOrder(subModule2.getId(), subModule3.getId());
    }

    @Test
    void shouldRejectUpdateForStudent() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "student@lms.com", "ROLE_STUDENT");
        LmsCodelab existingCodelab = codelabRepository.save(new LmsCodelab("Test codelab", "Beschrijving"));

        CodelabUpdateRequest updateRequest = new CodelabUpdateRequest(
                "Gehackte naam",
                "Nieuwe beschrijving",
                Set.of()
        );

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/codelabs/{id}", existingCodelab.getId())
                .then()
                .statusCode(403);
    }

    @Test
    void shouldRejectUpdateForInvalidId() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_COACH");
        Long nonExistentId = 999999L;

        CodelabUpdateRequest updateRequest = new CodelabUpdateRequest(
                "Nieuwe naam",
                "Nieuwe beschrijving",
                Set.of()
        );

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/codelabs/{id}", nonExistentId)
                .then()
                .statusCode(404);
    }

    @Test
    void shouldRejectUpdateForInvalidSubModuleId() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_COACH");
        LmsCodelab existingCodelab = codelabRepository.save(new LmsCodelab("Test codelab", "Beschrijving"));
        Long nonExistentSubModuleId = 888888L;

        CodelabUpdateRequest updateRequest = new CodelabUpdateRequest(
                "Nieuwe naam",
                "Nieuwe beschrijving",
                Set.of(nonExistentSubModuleId)
        );

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/codelabs/{id}", existingCodelab.getId())
                .then()
                .statusCode(404);
    }

    private LmsSubModule createSubModule(String name) {
        LmsSubModule subModule = new LmsSubModule();
        subModule.setName(name);
        return subModule;
    }
}
