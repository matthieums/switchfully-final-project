
package com.lms.lms.api.controller;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.repository.LmsClassRepository;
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

    @Test
    void shouldRejectForStudent() {
        LmsCourse course = new LmsCourse("coursexyz");
        Long courseId = courseRepository.save(course).getId();

        String token = JwtTestToken.getToken(jwtDecoder, clientId, "coach@lms.com", "ROLE_STUDENT");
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
        LmsCourse course = new LmsCourse("coursexyz");
        Long courseId = courseRepository.save(course).getId();
        String token = JwtTestToken.getToken(jwtDecoder, clientId, "coach@lms.com", "ROLE_COACH");

        ClassCreateRequest request = new ClassCreateRequest(
                "Java Fundamentals Class 2027",
                courseId
        );

        ClassResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/class")
                .then()
                .statusCode(201)
                .extract()
                .as(ClassResponse.class);

        LmsClass lmsClass = classRepository.findById(response.getId()).orElseThrow();
        Assertions.assertThat(lmsClass.getCourse().getId()).isEqualTo(courseId);
        Assertions.assertThat(lmsClass.getName()).isEqualTo(response.getName());
        Assertions.assertThat(lmsClass.getName()).isEqualTo("Java Fundamentals Class 2027");
    }

    @Test
    void shouldCreateClassWithNullCourse() {
        Long courseId = null;
        String token = JwtTestToken.getToken(jwtDecoder, clientId, "coach@lms.com", "ROLE_COACH");

        ClassCreateRequest request = new ClassCreateRequest(
                "Java Fundamentals Class 2027",
                courseId
        );

        ClassResponse response = given()
                .auth().oauth2(token)
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/class")
                .then()
                .statusCode(201)
                .extract()
                .as(ClassResponse.class);

        LmsClass lmsClass = classRepository.findById(response.getId()).orElseThrow();
        Assertions.assertThat(lmsClass.getName()).isEqualTo(response.getName());
        Assertions.assertThat(lmsClass.getName()).isEqualTo("Java Fundamentals Class 2027");
        Assertions.assertThat(lmsClass.getCourseId()).isNull();
    }
}
