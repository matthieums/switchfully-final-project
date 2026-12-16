package com.lms.lms.api.controller;

import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabCreatedResponse;
import com.lms.lms.api.dto.CodelabUpdateRequest;
import com.lms.lms.api.dto.CodelabDetailResponse;
import com.lms.lms.api.dto.LmsSubModuleSummaryResponse;
import com.lms.lms.api.dto.CodelabResponse;
import com.lms.lms.mapper.LmsCodelabMapper;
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
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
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

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Autowired
    private LmsCodelabRepository codelabRepository;

    @Autowired
    private LmsSubModuleRepository subModuleRepository;

    @Autowired
    private LmsCoachService coachService;

    @Autowired
    private LmsUserRepository userRepository;

    @Autowired
    private LmsStudentRepository studentRepository;

    @Autowired
    private LmsClassRepository classRepository;

    @Autowired
    private LmsCourseRepository courseRepository;

    @Autowired
    private LmsModuleRepository moduleRepository;

    @Autowired
    private JdbcTemplate jdbc;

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

        LmsCodelab existingCodelab = new LmsCodelab("Old name", "Ool description");
        existingCodelab.addSubModule(subModule1);
        existingCodelab = codelabRepository.save(existingCodelab);

        // We vervangen subModule1 door subModule2 en subModule3
        CodelabUpdateRequest updateRequest = new CodelabUpdateRequest(
                "New name",
                "New description",
                Set.of(subModule2.getId(), subModule3.getId())
        );

        // 2. Act: Voer het PUT-request uit
        CodelabDetailResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/codelabs/{id}", existingCodelab.getId())
                .then()
                .statusCode(200)
                .extract()
                .as(CodelabDetailResponse.class);

        // 3. Assert: Controleer zowel de HTTP-response als de database
        Assertions.assertThat(response.id()).isEqualTo(existingCodelab.getId());
        Assertions.assertThat(response.name()).isEqualTo("New name");
        Assertions.assertThat(response.description()).isEqualTo("New description");
        Assertions.assertThat(response.subModules())
                .extracting(LmsSubModuleSummaryResponse::subModuleId)
                .containsExactlyInAnyOrder(subModule2.getId(), subModule3.getId());
    }

    @Test
    void shouldRejectUpdateForStudent() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "student@lms.com", "ROLE_STUDENT");
        LmsCodelab existingCodelab = codelabRepository.save(new LmsCodelab("Test codelab", "Description"));

        CodelabUpdateRequest updateRequest = new CodelabUpdateRequest(
                "New name",
                "New description",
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
                "New name",
                "New description",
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
        LmsCodelab existingCodelab = codelabRepository.save(new LmsCodelab("Test codelab", "Description"));
        Long nonExistentSubModuleId = 888888L;

        CodelabUpdateRequest updateRequest = new CodelabUpdateRequest(
                "New name",
                "New description",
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

    // ---------- GET /codelabs/{codelabId} ----------

    @Test
    void shouldGetCodelabDetails() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_COACH");

        LmsSubModule subModule1 = subModuleRepository.save(createSubModule("Submodule A"));
        LmsSubModule subModule2 = subModuleRepository.save(createSubModule("Submodule B"));

        LmsCodelab existingCodelab = new LmsCodelab("Detail codelab", "Detail description");
        existingCodelab.addSubModule(subModule1);
        existingCodelab.addSubModule(subModule2);
        existingCodelab = codelabRepository.save(existingCodelab);

        CodelabDetailResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/codelabs/{codelabId}", existingCodelab.getId())
                .then()
                .statusCode(200)
                .extract()
                .as(CodelabDetailResponse.class);

        Assertions.assertThat(response.id()).isEqualTo(existingCodelab.getId());
        Assertions.assertThat(response.name()).isEqualTo("Detail codelab");
        Assertions.assertThat(response.description()).isEqualTo("Detail description");
        Assertions.assertThat(response.subModules())
                .extracting(LmsSubModuleSummaryResponse::subModuleId)
                .containsExactlyInAnyOrder(subModule1.getId(), subModule2.getId());
    }

    @Test
    void shouldGetCodelabDetailsWithoutSubModules() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_COACH");
        LmsCodelab existingCodelab = codelabRepository.save(new LmsCodelab("Lonely codelab", "No submodules"));

        CodelabDetailResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/codelabs/{codelabId}", existingCodelab.getId())
                .then()
                .statusCode(200)
                .extract()
                .as(CodelabDetailResponse.class);

        Assertions.assertThat(response.id()).isEqualTo(existingCodelab.getId());
        Assertions.assertThat(response.subModules()).isEmpty();
    }

    @Test
    void shouldAcceptGetCodelabForStudent() {
        String studentKeycloakId = UUID.randomUUID().toString();
        String email = "student-" + studentKeycloakId + "@test.com";

        LmsSubModule subModule =
                subModuleRepository.save(createSubModule("Test Submodule"));

        LmsCodelab codelab = new LmsCodelab("Test codelab", "Description");
        codelab.addSubModule(subModule);
        codelab = codelabRepository.save(codelab);

        LmsModule module = moduleRepository.save(new LmsModule("Test Module"));

        jdbc.update(
                "insert into lms.lms_module_sub_modules (module_id, sub_module_id) values (?, ?)",
                module.getId(),
                subModule.getId()
        );

        LmsCourse course = new LmsCourse("Test Course");
        course.addModule(module);
        course = courseRepository.save(course);

        LmsClass lmsClass = classRepository.save(
                new LmsClass("Test Class", course));

        LmsUser user = new LmsUser(
                studentKeycloakId,
                "Test",
                "Student",
                "Test Student",
                email
        );

        LmsStudent student = new LmsStudent(user);
        student.setLmsClass(lmsClass);
        studentRepository.save(student);

        String token = JwtTestToken.getToken(
                jwtDecoder,
                clientId,
                studentKeycloakId,
                email,
                "ROLE_STUDENT"
        );

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/codelabs/{codelabId}", codelab.getId())
                .then()
                .statusCode(200);
    }

    @Test
    void shouldReturnNotFoundForUnknownCodelabId() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_COACH");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/codelabs/{codelabId}", 999999L)
                .then()
                .statusCode(404);
    }

    @Test
    void shouldRejectGetCodelabWithoutToken() {
        LmsCodelab existingCodelab = codelabRepository.save(new LmsCodelab("Test codelab", "Description"));

        given()
                .port(port)
                .when()
                .get("/codelabs/{codelabId}", existingCodelab.getId())
                .then()
                .statusCode(401);
    }

    // ---------- GET /codelabs ----------

    @Test
    void shouldGetAllCodelabs() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_COACH");

        LmsCodelab codelab1 = codelabRepository.save(new LmsCodelab("List codelab 1", "First"));
        LmsCodelab codelab2 = codelabRepository.save(new LmsCodelab("List codelab 2", "Second"));

        List<CodelabResponse> response = List.of(given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/codelabs")
                .then()
                .statusCode(200)
                .extract()
                .as(CodelabResponse[].class));

        // The database is shared with the other tests, so only check that ours are present
        Assertions.assertThat(response)
                .contains(LmsCodelabMapper.toResponse(codelab1), LmsCodelabMapper.toResponse(codelab2));
    }

    @Test
    void shouldRejectGetAllCodelabsForStudent() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "student@lms.com", "ROLE_STUDENT");

        given()
                .auth().oauth2(token)
                .port(port)
                .when()
                .get("/codelabs")
                .then()
                .statusCode(403);
    }

    @Test
    void shouldRejectGetAllCodelabsWithoutToken() {
        given()
                .port(port)
                .when()
                .get("/codelabs")
                .then()
                .statusCode(401);
    }

    private LmsSubModule createSubModule(String name) {
        LmsSubModule subModule = new LmsSubModule();
        subModule.setName(name);
        return subModule;
    }
}