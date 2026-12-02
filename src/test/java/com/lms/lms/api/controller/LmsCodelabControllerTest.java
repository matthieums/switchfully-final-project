package com.lms.lms.api.controller;

import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabResponse;
import com.lms.lms.service.LmsCodelabService;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LmsCodelabControllerTest {
    @LocalServerPort
    private int port;
    @MockitoBean
    private LmsCodelabService lmsCodelabService;
/*
    @Test
    void shouldRejectInvalidRequest() {

        CodelabCreateRequest request = new CodelabCreateRequest(null, null);

        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/codelabs")
                .then()
                .statusCode(400);

        verifyNoInteractions(lmsCodelabService);
    }

    @Test
    void shouldCreateClass() {

        CodelabCreateRequest request = new CodelabCreateRequest("Java test", "introduction to unit tests");

        CodelabResponse response = new CodelabResponse(1L, request.name(), request.description());

        when(lmsCodelabService.createCodelab(any(CodelabCreateRequest.class)))
                .thenReturn(response);


        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/codelabs")
                .then()
                .statusCode(201)
                .body("id", equalTo(1))
                .body("name", equalTo("Java Fundamentals"))
                .body("courseId", equalTo(10));

        verify(lmsCodelabService, times(1))
                .createCodelab(any(CodelabCreateRequest.class));
    }

 */
}
