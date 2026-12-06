package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsModuleCreateRequest;
import com.lms.lms.api.dto.LmsModuleResponse;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.LmsModuleRepository;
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

import java.util.Set;
import java.util.UUID;

import static io.restassured.RestAssured.given;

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
}
