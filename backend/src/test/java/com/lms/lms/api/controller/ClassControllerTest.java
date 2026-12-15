package com.lms.lms.api.controller;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassResponse;
import com.lms.lms.domain.LmsClass;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.domain.LmsStudent;
import com.lms.lms.domain.LmsUser;
import com.lms.lms.repository.LmsClassRepository;
import com.lms.lms.repository.LmsCourseRepository;
import com.lms.lms.repository.LmsStudentRepository;
import com.lms.lms.service.LmsCoachService;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;

class ClassControllerTest extends IntegrationTestBase {

    @LocalServerPort
    private int port;

    @MockitoBean(name = "jwtDecoderByIssuerUri")
    private JwtDecoder jwtDecoder;

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Autowired
    private LmsClassRepository classRepository;
    @Autowired
    private LmsCourseRepository courseRepository;
    @Autowired
    private LmsStudentRepository studentRepository;
    @Autowired
    private LmsCoachService coachService;

    private String keycloakId;
    private LmsCoach coach;

    @BeforeEach
    void setup() {
        keycloakId = UUID.randomUUID().toString();

        LmsUser user = new LmsUser();
        user.setKeycloakId(keycloakId);
        user.setFirstname("Alice");
        user.setLastname("Smith");
        user.setDisplayName("Alice");
        user.setEmail("alice-" + UUID.randomUUID() + "@test.com");
        coach = new LmsCoach();
        coach.setLmsUsers(user);
        coachService.addCoach(coach);
    }

    // ---------- helpers ----------

    private String coachToken() {
        return JwtTestToken.getToken(jwtDecoder, clientId, keycloakId, "coach@lms.com", "ROLE_COACH");
    }

    private String otherCoachToken() {
        return JwtTestToken.getToken(jwtDecoder, clientId, UUID.randomUUID().toString(),
                "other-coach@lms.com", "ROLE_COACH");
    }

    private String studentToken(String sub) {
        return JwtTestToken.getToken(jwtDecoder, clientId, sub,
                "student-" + sub + "@lms.com", "ROLE_STUDENT");
    }

    private LmsClass persistClassWithCoach(String name, LmsCourse course) {
        LmsClass lmsClass = new LmsClass(name, course);
        lmsClass.addCoach(coach);
        return classRepository.save(lmsClass);
    }

    private LmsStudent persistStudentInClass(LmsClass c, String sub, String displayName) {
        LmsUser user = new LmsUser(sub, "Stu", "Dent", displayName,
                displayName.toLowerCase().replace(" ", "") + "-" + sub + "@lms.com");
        LmsStudent s = new LmsStudent(user);
        s.setLmsClass(c);
        return studentRepository.save(s);
    }

    private ValidatableResponse getOverview(String token, Long id) {
        return given().auth().oauth2(token).port(port)
                .when().get("/class/{id}", id)
                .then();
    }

    // ---------- POST /class ----------

    @Nested
    @DisplayName("POST /class")
    class CreateClass {

        @Test
        void shouldRejectForStudent() {
            String token = JwtTestToken.getToken(jwtDecoder, clientId, keycloakId,
                    "coach@lms.com", "ROLE_STUDENT");

            Long courseId = courseRepository.save(new LmsCourse("coursexyz")).getId();
            ClassCreateRequest request =
                    new ClassCreateRequest("Java Fundamentals Class 2027", courseId);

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
            Long courseId = courseRepository.save(new LmsCourse("coursexyz")).getId();
            ClassCreateRequest request =
                    new ClassCreateRequest("Java Fundamentals Class 2027", courseId);

            ClassResponse response = given()
                    .auth().oauth2(coachToken())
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
            ClassCreateRequest request =
                    new ClassCreateRequest("Java Fundamentals Class 2027", null);

            ClassResponse response = given()
                    .auth().oauth2(coachToken())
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
            Assertions.assertThat(lmsClass.getName()).isEqualTo("Java Fundamentals Class 2027");
            Assertions.assertThat(lmsClass.getCourseId()).isNull();
        }
    }

    // ---------- GET /class/{id} ----------

    @Nested
    @DisplayName("GET /class/{id}")
    class Overview {

        @Nested
        @DisplayName("as a coach of the class")
        class AsCoachOfTheClass {

            @Test
            void returnsStudentsAndCoaches() {
                LmsClass c = persistClassWithCoach("Java 2027", null);
                persistStudentInClass(c, UUID.randomUUID().toString(), "Annie");
                persistStudentInClass(c, UUID.randomUUID().toString(), "Bobby");

                getOverview(coachToken(), c.getId())
                        .statusCode(200)
                        .body("id", equalTo(c.getId().intValue()))
                        .body("name", equalTo("Java 2027"))
                        .body("students", hasSize(2))
                        .body("students.displayName", containsInAnyOrder("Annie", "Bobby"))
                        .body("coaches", hasSize(1))
                        .body("coaches[0].displayName", equalTo("Alice"));
            }

            @Test
            void includesCourseId() {
                LmsCourse course = courseRepository.save(new LmsCourse("coursexyz"));
                LmsClass c = persistClassWithCoach("Java 2027", course);

                getOverview(coachToken(), c.getId())
                        .log().body()
                        .statusCode(200)
                        .body("course.id", equalTo(course.getId().intValue()));
            }

            @Test
            void withoutCourseHasNullCourseId() {
                LmsClass c = persistClassWithCoach("Java 2027", null);

                getOverview(coachToken(), c.getId())
                        .statusCode(200)
                        .body("courseId", nullValue());
            }

            @Test
            void withoutStudentsReturnsEmptyList() {
                LmsClass c = persistClassWithCoach("Java 2027", null);

                getOverview(coachToken(), c.getId())
                        .statusCode(200)
                        .body("students", empty());
            }

            @Test
            void doesNotListStudentsOfOtherClasses() {
                LmsClass mine = persistClassWithCoach("Mine", null);
                LmsClass other = persistClassWithCoach("Other", null);
                persistStudentInClass(mine, UUID.randomUUID().toString(), "Mine Student");
                persistStudentInClass(other, UUID.randomUUID().toString(), "Other Student");

                getOverview(coachToken(), mine.getId())
                        .statusCode(200)
                        .body("students.displayName", contains("Mine Student"));
            }

            @Test
            void unknownClassReturns404() {
                getOverview(coachToken(), Long.MAX_VALUE).statusCode(404);
            }
        }

        @Nested
        @DisplayName("as a coach of another class")
        class AsOtherCoach {

            @Test
            void returns403() {
                LmsClass c = persistClassWithCoach("Java 2027", null);

                getOverview(otherCoachToken(), c.getId()).statusCode(403);
            }
        }

        @Nested
        @DisplayName("as a student")
        class AsStudent {

            @Test
            void inTheClassCanSeeIt() {
                LmsClass c = persistClassWithCoach("Java 2027", null);
                String sub = UUID.randomUUID().toString();
                persistStudentInClass(c, sub, "me@lms.com");

                getOverview(studentToken(sub), c.getId())
                        .statusCode(200)
                        .body("name", equalTo("Java 2027"));
            }

            @Test
            void inAnotherClassGets403() {
                LmsClass mine = persistClassWithCoach("Mine", null);
                LmsClass other = persistClassWithCoach("Other", null);
                String sub = UUID.randomUUID().toString();
                persistStudentInClass(mine, sub, "me@lms.com");

                getOverview(studentToken(sub), other.getId()).statusCode(403);
            }

            @Test
            void withoutAnyClassGets403() {
                LmsClass c = persistClassWithCoach("Java 2027", null);

                getOverview(studentToken(UUID.randomUUID().toString()), c.getId())
                        .statusCode(403);
            }
        }

        @Nested
        @DisplayName("without proper credentials")
        class WithoutAccess {

            @Test
            void noTokenReturns401() {
                LmsClass c = persistClassWithCoach("Java 2027", null);

                given().port(port)
                        .when().get("/class/{id}", c.getId())
                        .then().statusCode(401);
            }

            @Test
            void noKnownRoleReturns403() {
                LmsClass c = persistClassWithCoach("Java 2027", null);
                String token = JwtTestToken.getToken(jwtDecoder, clientId,
                        UUID.randomUUID().toString(), "nobody@lms.com");   // no roles

                getOverview(token, c.getId()).statusCode(403);
            }
        }
    }
}