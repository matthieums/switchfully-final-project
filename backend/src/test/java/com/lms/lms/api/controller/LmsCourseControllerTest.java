package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsCourseCreateRequest;
import com.lms.lms.api.dto.LmsCourseCreatedResponse;
import com.lms.lms.api.dto.LmsCourseUpdateRequest;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.repository.LmsCourseRepository;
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

import java.util.UUID;

import static io.restassured.RestAssured.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class LmsCourseControllerTest extends IntegrationTestBase {

    @LocalServerPort
    private int port;

    @MockitoBean(name = "jwtDecoderByIssuerUri")
    private JwtDecoder jwtDecoder;

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Autowired
    private LmsCourseRepository courseRepository;

    private final String keycloakId = UUID.randomUUID().toString();

    private String getTokenForRoleCoach() {
        return JwtTestToken.getToken(
                jwtDecoder,
                clientId,
                keycloakId,
                "coach@lms.com",
                "ROLE_COACH");
    }

    private String getTokenForRoleStudent() {
        return JwtTestToken.getToken(
                jwtDecoder,
                clientId,
                keycloakId,
                "coach@lms.com",
                "ROLE_STUDENT");
    }

    @Test
    void givenAllInputsOk_createCourse201() {
        String token = getTokenForRoleCoach();
        LmsCourseCreateRequest request = new LmsCourseCreateRequest("Java Course");

        LmsCourseCreatedResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/courses")
                .then()
                .statusCode(201)
                .extract()
                .as(LmsCourseCreatedResponse.class);

        // The response reflects the request
        Assertions.assertThat(response.id()).isNotNull();
        Assertions.assertThat(response.name()).isEqualTo("Java Course");
    }

    @Test
    void givenUserStudent_whenCreateCourse_shouldGet403() {
        String token = getTokenForRoleStudent();
        LmsCourseCreateRequest request = new LmsCourseCreateRequest("Java Course");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/courses")
                .then()
                .statusCode(403);
    }

    @Test
    void givenMissingFieldName_whenCreateCourse_shouldGet400() {
        String token = getTokenForRoleStudent();
        LmsCourseCreateRequest request = new LmsCourseCreateRequest("");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/courses")
                .then()
                .statusCode(400);
    }

    @Test
    void givenExistingCourse_whenUpdateCourseName_shouldGet200AndUpdatedName() {
        String token = getTokenForRoleCoach();

        // Given: an existing course
        LmsCourseCreatedResponse created = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(new LmsCourseCreateRequest("Java Course"))
                .when()
                .post("/courses")
                .then()
                .statusCode(201)
                .extract()
                .as(LmsCourseCreatedResponse.class);

        LmsCourseUpdateRequest updateRequest =
                new LmsCourseUpdateRequest(created.id(), "Advanced Java Course");

        // When: the coach renames it
        LmsCourseCreatedResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/courses")
                .then()
                .statusCode(200)
                .extract()
                .as(LmsCourseCreatedResponse.class);

        // Then: the response reflects the new name
        Assertions.assertThat(response.id()).isEqualTo(created.id());
        Assertions.assertThat(response.name()).isEqualTo("Advanced Java Course");

        // And: the change is saved in the database
        Assertions.assertThat(courseRepository.findById(created.id()))
                .get()
                .extracting(LmsCourse::getName)
                .isEqualTo("Advanced Java Course");
    }

    @Test
    void givenNonExistingCourse_whenUpdateCourse_shouldGet404() {
        String token = getTokenForRoleCoach();
        LmsCourseUpdateRequest request =
                new LmsCourseUpdateRequest(Long.MAX_VALUE, "Advanced Java Course");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/courses")
                .then()
                .statusCode(404);
    }

    @Test
    void givenExistingCourse_whenUpdateByStudent_shouldGet403() {
        String token = getTokenForRoleCoach();


        // Given: an existing course
        LmsCourseCreatedResponse created = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(new LmsCourseCreateRequest("Java Course"))
                .when()
                .post("/courses")
                .then()
                .statusCode(201)
                .extract()
                .as(LmsCourseCreatedResponse.class);

        LmsCourseUpdateRequest updateRequest =
                new LmsCourseUpdateRequest(created.id(), "Advanced Java Course");

        String tokenStudent = getTokenForRoleStudent();
        // When: the coach renames it
        given()
                .auth().oauth2(tokenStudent)
                .port(port)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/courses")
                .then()
                .statusCode(403);
    }


}

