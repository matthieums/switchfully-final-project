
package com.lms.lms.api.controller;

import com.lms.lms.api.dto.ClassCreateRequest;
import com.lms.lms.api.dto.ClassCreatedResponse;
import com.lms.lms.service.LmsClassService;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClassControllerTest {

    @LocalServerPort
    private int port;

    @MockitoBean
    private LmsClassService lmsClassService;

    @Test
    void shouldRejectInvalidRequest() {

        ClassCreateRequest request = new ClassCreateRequest(null, null);

        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/class")
                .then()
                .statusCode(400);

        verifyNoInteractions(lmsClassService);
    }

    @Test
    void shouldCreateClass() {

        ClassCreateRequest request = new ClassCreateRequest(
                "Java Fundamentals",
                10L
        );

        ClassCreatedResponse response = new ClassCreatedResponse()
                .withId(1L)
                .withName(request.name())
                .withCourseId(request.courseId());

        when(lmsClassService.createClass(any(ClassCreateRequest.class)))
                .thenReturn(response);

        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/class")
                .then()
                .statusCode(201)
                .body("id", equalTo(1))
                .body("name", equalTo("Java Fundamentals"))
                .body("courseId", equalTo(10));

        verify(lmsClassService, times(1))
                .createClass(any(ClassCreateRequest.class));
    }
}
