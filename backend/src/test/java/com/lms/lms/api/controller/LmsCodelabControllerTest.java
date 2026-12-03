package com.lms.lms.api.controller;

import com.lms.lms.api.dto.ClassCreatedResponse;
import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabCreatedResponse;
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

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.mockito.ArgumentMatchers.any;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class LmsCodelabControllerTest {
    @LocalServerPort
    private int port;

    @MockitoBean(name = "jwtDecoderByIssuerUri")               // org.springframework.test.context.bean.override.mockito
    private JwtDecoder jwtDecoder;

    @Value("${petinder.keycloak.client-id}")
    private String clientId;

    @Autowired
    private LmsCodelabRepository codelabRepository;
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

}
