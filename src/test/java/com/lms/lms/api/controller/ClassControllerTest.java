
package com.lms.lms.api.controller;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassCreatedResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsUser;
import com.lms.lms.repository.LmsClassRepository;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.UserRepository;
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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ClassControllerTest {

    @LocalServerPort
    private int port;

    @MockitoBean(name = "jwtDecoderByIssuerUri")               // org.springframework.test.context.bean.override.mockito
    private JwtDecoder jwtDecoder;

    @Value("${petinder.keycloak.client-id}")
    private String clientId;

    @Autowired
    private LmsClassRepository classRepository;
    @Autowired
    private LmsCourseRepository courseRepository;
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

        LmsCourse course = new LmsCourse("coursexyz");
        Long courseId = courseRepository.save(course).getId();
        ClassCreateRequest request = new ClassCreateRequest(
                "Java Fundamentals Class 2027",
                courseId
        );

        given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/class")
                .then()
                .statusCode(403);

    }

    @Test
    void shouldCreateClass() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_COACH");

        LmsCourse course = new LmsCourse("coursexyz");
        Long courseId = courseRepository.save(course).getId();

        ClassCreateRequest request = new ClassCreateRequest(
                "Java Fundamentals Class 2027",
                courseId
        );

        ClassCreatedResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/class")
                .then()
                .statusCode(201)
                .extract()
                .as(ClassCreatedResponse.class);

        LmsClass lmsClass = classRepository.findById(response.getId()).orElseThrow();
        Assertions.assertThat(lmsClass.getCourse().getId()).isEqualTo(courseId);
        Assertions.assertThat(lmsClass.getName()).isEqualTo(response.getName());
        Assertions.assertThat(lmsClass.getName()).isEqualTo("Java Fundamentals Class 2027");
    }

    @Test
    void shouldCreateClassWithNullCourse() {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_COACH");

        ClassCreateRequest request = new ClassCreateRequest(
                "Java Fundamentals Class 2027",
                null
        );

        ClassCreatedResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/class")
                .then()
                .statusCode(201)
                .extract()
                .as(ClassCreatedResponse.class);

        LmsClass lmsClass = classRepository.findById(response.getId()).orElseThrow();
        Assertions.assertThat(lmsClass.getName()).isEqualTo(response.getName());
        Assertions.assertThat(lmsClass.getName()).isEqualTo("Java Fundamentals Class 2027");
        Assertions.assertThat(lmsClass.getCourseId()).isNull();
    }
}
