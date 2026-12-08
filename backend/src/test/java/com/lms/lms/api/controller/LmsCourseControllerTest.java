package com.lms.lms.api.controller;

import com.lms.lms.api.dto.*;
import com.lms.lms.domain.*;
import com.lms.lms.repository.*;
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
import static org.assertj.core.api.Assertions.assertThat;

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
    @Autowired
    private LmsModuleRepository moduleRepository;
    @Autowired
    private LmsClassRepository classRepository;
    @Autowired
    private LmsUserRepository userRepository;
    @Autowired
    private LmsStudentRepository studentRepository;
    @Autowired
    private TransactionTemplate transactionTemplate;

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
                "student@lms.com",
                "ROLE_STUDENT");
    }

    private LmsCourse saveCourseWithModules(String name, String... moduleNames) {
        return transactionTemplate.execute(status -> {
            LmsCourse course = new LmsCourse(name);
            for (String moduleName : moduleNames) {
                LmsModule module = new LmsModule(moduleName);
                course.addModule(moduleRepository.save(module));
            }
            return courseRepository.save(course);
        });
    }

    private LmsClass saveClass(String name, LmsCourse course) {
        return classRepository.save(new LmsClass(name, course));
    }

    private LmsUser createStudentUser() {
        return new LmsUser(
                keycloakId,
                "student",
                "lastname",
                "stu",
                "stu@student");
    }

    private LmsStudent saveStudent(LmsClass lmsClass) {
        LmsUser user = createStudentUser();
        return studentRepository.save(new LmsStudent(user, lmsClass));
    }

    @Test
    void givenStudentWithAssignedClass_whenGettingCourseForStudent_getCorrectCourse() {
        LmsCourse course1 = saveCourseWithModules("course1", "module1-1", "module1-2", "module1-3");
        LmsCourse course2 = saveCourseWithModules("course2", "module2-1", "module2-2", "module2-3");
        LmsCourse course3 = saveCourseWithModules("course3", "module3-1", "module3-2", "module3-3");
        LmsClass class1 = saveClass("Class1", course1);
        LmsClass class2 = saveClass("Class2", course2);
        LmsClass class3 = saveClass("Class1", course3);
        LmsStudent student = saveStudent(class2);
        //student.setLmsClass(class2);

        LmsCourseIncludeModulesResponse response = given()
                .auth().oauth2(getTokenForRoleStudent())
                .port(port)
                .when()
                .get("/courses/me")
                .then()
                .statusCode(200)
                .extract()
                .as(LmsCourseIncludeModulesResponse.class);

        assertThat(response.name()).isEqualTo("Class2");
        assertThat(response.modules()).hasSize(2)
                .extracting(LmsModuleResponse::getName)
                .contains("Module 1", "Module 2");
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

