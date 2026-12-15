package com.lms.lms.api.controller;

import com.lms.lms.api.dto.*;
import com.lms.lms.domain.*;
import com.lms.lms.repository.*;
import io.restassured.http.ContentType;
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

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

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

    private void saveStudent(LmsClass lmsClass) {
        LmsUser user = createStudentUser();
        studentRepository.save(new LmsStudent(user, lmsClass));
    }

    @Test
    void givenStudentWithAssignedClass_whenGettingCourseForStudent_getCorrectCourse() {
        LmsCourse course1 = saveCourseWithModules("course1", "module1-1", "module1-2", "module1-3");
        LmsCourse course2 = saveCourseWithModules("course2", "module2-1", "module2-2", "module2-3");
        LmsCourse course3 = saveCourseWithModules("course3", "module3-1", "module3-2", "module3-3");
        saveClass("Class1", course1);
        LmsClass class2 = saveClass("Class2", course2);
        saveClass("Class3", course3);
        saveStudent(class2);

        LmsCourseIncludeModulesResponse response = given()
                .auth().oauth2(getTokenForRoleStudent())
                .port(port)
                .when()
                .get("/courses/me")
                .then()
                .statusCode(200)
                .extract()
                .as(LmsCourseIncludeModulesResponse.class);

        assertThat(response.name()).isEqualTo("course2");
        assertThat(response.modules()).hasSize(3)
                .extracting(LmsModuleResponse::getName)
                .contains("module2-1", "module2-3", "module2-2");
    }

    @Test
    void givenStudentWithoutClass_whenGettingCourseForStudent_shouldGet409() {
        saveCourseWithModules("course1", "module1-1");
        saveStudent(null);

        given()
                .auth().oauth2(getTokenForRoleStudent())
                .port(port)
                .when()
                .get("/courses/me")
                .then()
                .statusCode(409);
    }

    @Test
    void givenUserCoach_whenGettingCourseForStudent_shouldGet403() {
        LmsCourse course = saveCourseWithModules("course1", "module1-1");
        saveStudent(saveClass("Class1", course));

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .get("/courses/me")
                .then()
                .statusCode(403);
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

        assertThat(response.id()).isNotNull();
        assertThat(response.name()).isEqualTo("Java Course");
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
        String token = getTokenForRoleCoach();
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
                new LmsCourseUpdateRequest("Advanced Java Course");

        LmsCourseCreatedResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/courses/{id}", created.id())
                .then()
                .statusCode(200)
                .extract()
                .as(LmsCourseCreatedResponse.class);

        assertThat(response.id()).isEqualTo(created.id());
        assertThat(response.name()).isEqualTo("Advanced Java Course");

        assertThat(courseRepository.findById(created.id()))
                .get()
                .extracting(LmsCourse::getName)
                .isEqualTo("Advanced Java Course");
    }

    @Test
    void givenNonExistingCourse_whenUpdateCourse_shouldGet404() {
        String token = getTokenForRoleCoach();
        LmsCourseUpdateRequest request =
                new LmsCourseUpdateRequest("Advanced Java Course");

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/courses/{id}", Long.MAX_VALUE)
                .then()
                .statusCode(404);
    }

    @Test
    void givenExistingCourse_whenUpdateByStudent_shouldGet403() {
        String token = getTokenForRoleCoach();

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
                new LmsCourseUpdateRequest("Advanced Java Course");

        String tokenStudent = getTokenForRoleStudent();

        given()
                .auth().oauth2(tokenStudent)
                .port(port)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/courses/{id}", created.id())
                .then()
                .statusCode(403);
    }

    // ---------------------------------------------------------------------
    // GET /courses/{id}
    // ---------------------------------------------------------------------

    @Test
    void givenExistingCourse_whenGetCourseByCoach_shouldGet200WithModules() {
        LmsCourse course = saveCourseWithModules("Java Course", "Basics", "OOP");

        LmsCourseIncludeModulesResponse response = given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .get("/courses/{id}", course.getId())
                .then()
                .statusCode(200)
                .extract()
                .as(LmsCourseIncludeModulesResponse.class);

        assertThat(response.name()).isEqualTo("Java Course");
        assertThat(response.modules())
                .extracting(LmsModuleResponse::getName)
                .containsExactlyInAnyOrder("Basics", "OOP");
    }

    @Test
    void givenNonExistingCourse_whenGetCourse_shouldGet404() {
        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .get("/courses/{id}", Long.MAX_VALUE)
                .then()
                .statusCode(404);
    }

    @Test
    void givenUserStudent_whenGetCourse_shouldGet403() {
        LmsCourse course = saveCourseWithModules("Java Course", "Basics");

        given()
                .auth().oauth2(getTokenForRoleStudent())
                .port(port)
                .when()
                .get("/courses/{id}", course.getId())
                .then()
                .statusCode(403);
    }

    // ---------------------------------------------------------------------
    // PUT /courses/{courseId}/modules/{moduleId}
    // ---------------------------------------------------------------------

    private Set<Long> moduleIdsOfCourse(Long courseId) {
        return transactionTemplate.execute(status ->
                courseRepository.findById(courseId).orElseThrow()
                        .getModules().stream()
                        .map(LmsModule::getId)
                        .collect(Collectors.toSet()));
    }

    @Test
    void givenExistingCourseAndModule_whenAddModule_shouldGet204AndLinkModule() {
        LmsCourse course = saveCourseWithModules("Java Course");
        LmsModule module = moduleRepository.save(new LmsModule("Streams"));

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .put("/courses/{courseId}/modules/{moduleId}", course.getId(), module.getId())
                .then()
                .statusCode(204);

        assertThat(moduleIdsOfCourse(course.getId())).containsExactly(module.getId());
    }

    @Test
    void givenCourseWithModules_whenAddModule_shouldKeepExistingModules() {
        LmsCourse course = saveCourseWithModules("Java Course", "Basics");
        Set<Long> before = moduleIdsOfCourse(course.getId());
        LmsModule module = moduleRepository.save(new LmsModule("Streams"));

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .put("/courses/{courseId}/modules/{moduleId}", course.getId(), module.getId())
                .then()
                .statusCode(204);

        assertThat(moduleIdsOfCourse(course.getId()))
                .containsAll(before)
                .contains(module.getId())
                .hasSize(before.size() + 1);
    }

    @Test
    void givenNonExistingCourse_whenAddModule_shouldGet404() {
        LmsModule module = moduleRepository.save(new LmsModule("Streams"));

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .put("/courses/{courseId}/modules/{moduleId}", Long.MAX_VALUE, module.getId())
                .then()
                .statusCode(404);
    }

    @Test
    void givenNonExistingModule_whenAddModule_shouldGet404() {
        LmsCourse course = saveCourseWithModules("Java Course");

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .put("/courses/{courseId}/modules/{moduleId}", course.getId(), Long.MAX_VALUE)
                .then()
                .statusCode(404);

        assertThat(moduleIdsOfCourse(course.getId())).isEmpty();
    }

    // ---------------------------------------------------------------------
    // DELETE /courses/{courseId}/modules/{moduleId}
    // ---------------------------------------------------------------------

    @Test
    void givenCourseWithModule_whenRemoveModule_shouldGet204AndUnlinkModule() {
        LmsCourse course = saveCourseWithModules("Java Course", "Basics");
        Long moduleId = moduleIdsOfCourse(course.getId()).iterator().next();

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .delete("/courses/{courseId}/modules/{moduleId}", course.getId(), moduleId)
                .then()
                .statusCode(204);

        assertThat(moduleIdsOfCourse(course.getId())).isEmpty();
    }

    @Test
    void givenCourseWithModule_whenRemoveModule_shouldNotDeleteModuleItself() {
        LmsCourse course = saveCourseWithModules("Java Course", "Basics");
        Long moduleId = moduleIdsOfCourse(course.getId()).iterator().next();

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .delete("/courses/{courseId}/modules/{moduleId}", course.getId(), moduleId)
                .then()
                .statusCode(204);

        assertThat(moduleRepository.findById(moduleId)).isPresent();
    }

    @Test
    void givenCourseWithModules_whenRemoveOneModule_shouldKeepOtherModules() {
        LmsCourse course = saveCourseWithModules("Java Course", "Basics", "OOP", "Streams");
        Set<Long> before = moduleIdsOfCourse(course.getId());
        Long toRemove = before.iterator().next();

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .delete("/courses/{courseId}/modules/{moduleId}", course.getId(), toRemove)
                .then()
                .statusCode(204);

        assertThat(moduleIdsOfCourse(course.getId()))
                .hasSize(before.size() - 1)
                .doesNotContain(toRemove)
                .containsExactlyInAnyOrderElementsOf(
                        before.stream().filter(id -> !id.equals(toRemove)).toList());
    }

    @Test
    void givenNonExistingCourse_whenRemoveModule_shouldGet404() {
        LmsModule module = moduleRepository.save(new LmsModule("Streams"));

        given()
                .auth().oauth2(getTokenForRoleCoach())
                .port(port)
                .when()
                .delete("/courses/{courseId}/modules/{moduleId}", Long.MAX_VALUE, module.getId())
                .then()
                .statusCode(404);
    }
}