package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsStudentUpdateRequest;
import com.lms.lms.api.dto.StudentResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.domain.LmsUser;
import com.lms.lms.repository.LmsClassRepository;
import com.lms.lms.repository.LmsCoachRepository;
import com.lms.lms.repository.LmsStudentRepository;
import com.lms.lms.repository.LmsUserRepository;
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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class LmsStudentControllerTest {

    @LocalServerPort
    private int port;

    @MockitoBean(name = "jwtDecoderByIssuerUri")
    private JwtDecoder jwtDecoder;

    @Value("${petinder.keycloak.client-id}")
    private String clientId;

    @Autowired
    private LmsUserRepository lmsUserRepository;
    @Autowired
    private LmsStudentRepository lmsStudentRepository;
    @Autowired
    private LmsClassRepository lmsClassRepository;

    private final String keycloakId = UUID.randomUUID().toString();
    @Autowired
    private LmsCoachRepository lmsCoachRepository;

    private String getTokenForRoleStudent(String email) {
        return JwtTestToken.getToken(
                jwtDecoder,
                clientId,
                keycloakId,
                email,
                "ROLE_STUDENT");
    }

    private LmsStudent persistStudent(String keycloakId,
                                      String firstname,
                                      String lastname,
                                      String displayName,
                                      String email) {
        LmsUser user = new LmsUser(keycloakId,
                firstname,
                lastname,
                displayName,
                email);
        LmsStudent student = new LmsStudent(user);
        return lmsStudentRepository.save(student);
    }

    @BeforeEach
    void clean() {
        lmsStudentRepository.deleteAll();
        lmsCoachRepository.deleteAll();
        lmsUserRepository.deleteAll();
    }

    @Test
    void givenExistingStudent_whenFetchingProfile_getProfile() {
        LmsStudent student = persistStudent(keycloakId,
                "Stu",
                "Dent",
                "Super Student",
                "stu@stu.com");

        String token = getTokenForRoleStudent(student.getLmsUser().getEmail());

        StudentResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .when()
                .get("/students/me")
                .then()
                .statusCode(200)
                .extract()
                .as(StudentResponse.class);

        Assertions.assertThat(response.id()).isEqualTo(student.getId());
    }

    @Test
    void givenNonExistingStudent_whenFetchingProfile_get404() {
        String badKeycloakId = UUID.randomUUID().toString();
        String token = JwtTestToken.getToken(
                jwtDecoder,
                clientId,
                badKeycloakId,
                "does@not.exist",
                "ROLE_STUDENT");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .when()
                .get("/students/me")
                .then()
                .statusCode(404);
    }

    @Test
    void givenNoToken_whenFetchingOwnProfile_thenReturns401() {
        given()
                .port(port)
                .when()
                .get("/students/me")
                .then()
                .statusCode(401);
    }

    @Test
    void givenExistingStudent_whenUpdatingProfile_thenReturnsUpdatedProfileAndPersistsChanges() {
        LmsStudent student = persistStudent(keycloakId,
                "Stu",
                "Dent",
                "Super Student",
                "stu@stu.com");

        String token = getTokenForRoleStudent(student.getLmsUser().getEmail());

        LmsStudentUpdateRequest request = new LmsStudentUpdateRequest(
                student.getId(),
                "Stuart",
                "Denton",
                "Mega Student",
                "stuart@stu.com",
                null);

        StudentResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/students")
                .then()
                .statusCode(200)
                .extract()
                .as(StudentResponse.class);

        Assertions.assertThat(response.id()).isEqualTo(student.getId());
        Assertions.assertThat(response.firstname()).isEqualTo("Stuart");
        Assertions.assertThat(response.lastname()).isEqualTo("Denton");
        Assertions.assertThat(response.displayName()).isEqualTo("Mega Student");
        Assertions.assertThat(response.email()).isEqualTo("stuart@stu.com");
        Assertions.assertThat(response.lmsClassName()).isNull();

        LmsUser updatedUser = lmsStudentRepository.findById(student.getId())
                .orElseThrow()
                .getLmsUser();
        Assertions.assertThat(updatedUser.getFirstname()).isEqualTo("Stuart");
        Assertions.assertThat(updatedUser.getLastname()).isEqualTo("Denton");
        Assertions.assertThat(updatedUser.getDisplayName()).isEqualTo("Mega Student");
        Assertions.assertThat(updatedUser.getEmail()).isEqualTo("stuart@stu.com");
    }

    @Test
    void givenStudentInClass_whenUpdatingProfileWithOtherClass_thenStudentIsMovedToNewClass() {
        LmsClass originalClass = lmsClassRepository.save(new LmsClass("Java September 2026", null));
        LmsClass newClass = lmsClassRepository.save(new LmsClass("Java January 2027", null));

        LmsStudent student = persistStudent(keycloakId,
                "Stu",
                "Dent",
                "Super Student",
                "stu@stu.com");
        student.setLmsClass(originalClass);
        student = lmsStudentRepository.save(student);

        String token = getTokenForRoleStudent(student.getLmsUser().getEmail());

        LmsStudentUpdateRequest request = new LmsStudentUpdateRequest(
                student.getId(),
                "Stu",
                "Dent",
                "Super Student",
                "stu@stu.com",
                newClass.getId());

        StudentResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/students")
                .then()
                .statusCode(200)
                .extract()
                .as(StudentResponse.class);

        Assertions.assertThat(response.id()).isEqualTo(student.getId());
        Assertions.assertThat(response.lmsClassName()).isEqualTo("Java January 2027");

        LmsStudent updatedStudent = lmsStudentRepository.findById(student.getId()).orElseThrow();
        Assertions.assertThat(updatedStudent.getLmsClass()).isNotNull();
        Assertions.assertThat(updatedStudent.getLmsClass().getId()).isEqualTo(newClass.getId());
    }

    @Test
    void givenStudentInClass_whenUpdatingProfileWithNonExistingClass_thenReturns404AndNothingChanges() {
        LmsClass originalClass = lmsClassRepository.save(new LmsClass("Java September 2026", null));

        LmsStudent student = persistStudent(keycloakId,
                "Stu",
                "Dent",
                "Super Student",
                "stu@stu.com");
        student.setLmsClass(originalClass);
        student = lmsStudentRepository.save(student);

        String token = getTokenForRoleStudent(student.getLmsUser().getEmail());

        Long nonExistingClassId = Long.MAX_VALUE;

        LmsStudentUpdateRequest request = new LmsStudentUpdateRequest(
                student.getId(),
                "Stuart",
                "Denton",
                "Mega Student",
                "stuart@stu.com",
                nonExistingClassId);

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/students")
                .then()
                .statusCode(404);

        LmsStudent unchangedStudent = lmsStudentRepository.findById(student.getId()).orElseThrow();
        Assertions.assertThat(unchangedStudent.getLmsClass().getId()).isEqualTo(originalClass.getId());
        Assertions.assertThat(unchangedStudent.getLmsUser().getFirstname()).isEqualTo("Stu");
        Assertions.assertThat(unchangedStudent.getLmsUser().getLastname()).isEqualTo("Dent");
        Assertions.assertThat(unchangedStudent.getLmsUser().getDisplayName()).isEqualTo("Super Student");
        Assertions.assertThat(unchangedStudent.getLmsUser().getEmail()).isEqualTo("stu@stu.com");
    }


}
