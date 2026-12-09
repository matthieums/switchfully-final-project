package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsCodelabCommentCreateRequest;
import com.lms.lms.api.dto.LmsCodelabCommentResponse;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.domain.LmsCodelabComment;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.domain.LmsUser;
import com.lms.lms.repository.*;
import io.restassured.common.mapper.TypeRef;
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

import java.util.List;
import java.util.UUID;

import static io.restassured.RestAssured.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class LmsCodelabCommentControllerTest extends IntegrationTestBase {

    @LocalServerPort
    private int port;

    @MockitoBean(name = "jwtDecoderByIssuerUri")
    private JwtDecoder jwtDecoder;

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Autowired
    private LmsCodelabCommentRepository commentRepository;

    @Autowired
    private LmsCodelabRepository codelabRepository;

    @Autowired
    private LmsStudentRepository lmsStudentRepository;

    private final String studentKeycloakId = UUID.randomUUID().toString();
    private final String otherStudentKeycloakId = UUID.randomUUID().toString();
    private final String coachKeycloakId = UUID.randomUUID().toString();

    private LmsStudent loggedInStudent;
    private LmsStudent otherStudent;
    private LmsCodelab savedCodelab;

    private LmsStudent persistStudent(String keycloakId,
                                      String firstname,
                                      String lastname,
                                      String displayName,
                                      String email) {
        LmsUser user = new LmsUser(keycloakId, firstname, lastname, displayName, email);
        LmsStudent student = new LmsStudent(user);
        return lmsStudentRepository.save(student);
    }

    private String getTokenForRoleStudent(String keycloakId, String email) {
        return JwtTestToken.getToken(
                jwtDecoder,
                clientId,
                keycloakId,
                email,
                "ROLE_STUDENT");
    }

    private String getTokenForRoleCoach() {
        return JwtTestToken.getToken(
                jwtDecoder,
                clientId,
                coachKeycloakId,
                "coach@lms.com",
                "ROLE_COACH");
    }

    @BeforeEach
    void setup() {
        loggedInStudent = persistStudent(
                studentKeycloakId,
                "Stu",
                "Dent",
                "A Student",
                "stu@stu.com");

        otherStudent = persistStudent(
                otherStudentKeycloakId,
                "Other",
                "Student",
                "Other Student",
                "other@stu.com");

        savedCodelab = codelabRepository.save(new LmsCodelab("Spring Boot Codelab", "API's with Spring Boot"));
    }

    // --- CREATE COMMENT TESTS ---

    @Test
    void givenAllInputsOk_whenCreateComment_shouldGet201AndPersistComment() {
        String token = getTokenForRoleStudent(studentKeycloakId, loggedInStudent.getLmsUser().getEmail());
        LmsCodelabCommentCreateRequest request = new LmsCodelabCommentCreateRequest("Good exercise!");

        LmsCodelabCommentResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/codelabs/" + savedCodelab.getId() + "/comments")
                .then()
                .statusCode(201)
                .extract()
                .as(LmsCodelabCommentResponse.class);

        Assertions.assertThat(response.id()).isNotNull();
        Assertions.assertThat(response.comment()).isEqualTo("Good exercise!");
        Assertions.assertThat(response.createdAt()).isNotNull();

        Assertions.assertThat(commentRepository.findById(response.id())).isPresent();
    }

    @Test
    void givenUserCoach_whenCreateComment_shouldGet403() {
        String token = getTokenForRoleCoach();
        LmsCodelabCommentCreateRequest request = new LmsCodelabCommentCreateRequest("Even better exercise!!!");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/codelabs/" + savedCodelab.getId() + "/comments")
                .then()
                .statusCode(403);
    }

    @Test
    void givenBlankComment_whenCreateComment_shouldGet400() {
        String token = getTokenForRoleStudent(studentKeycloakId, loggedInStudent.getLmsUser().getEmail());
        LmsCodelabCommentCreateRequest request = new LmsCodelabCommentCreateRequest("");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/codelabs/" + savedCodelab.getId() + "/comments")
                .then()
                .statusCode(400);
    }

    @Test
    void givenNonExistingCodelab_whenCreateComment_shouldGet404() {
        String token = getTokenForRoleStudent(studentKeycloakId, loggedInStudent.getLmsUser().getEmail());
        LmsCodelabCommentCreateRequest request = new LmsCodelabCommentCreateRequest("Some notes");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/codelabs/" + Long.MAX_VALUE + "/comments")
                .then()
                .statusCode(404);
    }

    // --- GET COMMENTS TESTS ---

    @Test
    void givenExistingComments_whenGetComments_shouldGet200AndOnlyReturnOwnComments() {
        String token = getTokenForRoleStudent(studentKeycloakId, loggedInStudent.getLmsUser().getEmail());

        commentRepository.save(new LmsCodelabComment(loggedInStudent, savedCodelab, "First note"));
        commentRepository.save(new LmsCodelabComment(loggedInStudent, savedCodelab, "Second note"));
        commentRepository.save(new LmsCodelabComment(otherStudent, savedCodelab, "Other students comment"));

        List<LmsCodelabCommentResponse> responses = given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/codelabs/" + savedCodelab.getId() + "/comments")
                .then()
                .statusCode(200)
                .extract()
                .as(new TypeRef<>() {
                });

        Assertions.assertThat(responses).hasSize(2);
        Assertions.assertThat(responses)
                .extracting(LmsCodelabCommentResponse::comment)
                .containsExactly("First note", "Second note");
    }

    @Test
    void givenUserCoach_whenGetComments_shouldGet403() {
        String token = getTokenForRoleCoach();

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/codelabs/" + savedCodelab.getId() + "/comments")
                .then()
                .statusCode(403);
    }

    @Test
    void givenNonExistingCodelab_whenGetComments_shouldGet404() {
        String token = getTokenForRoleStudent(studentKeycloakId, loggedInStudent.getLmsUser().getEmail());

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/codelabs/" + Long.MAX_VALUE + "/comments")
                .then()
                .statusCode(404);
    }
}