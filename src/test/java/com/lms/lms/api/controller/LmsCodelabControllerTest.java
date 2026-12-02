package com.lms.lms.api.controller;

import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabResponse;
import com.lms.lms.domain.LmsCoach;
import com.lms.lms.repository.UserRepository;
import com.lms.lms.service.LmsCodelabService;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LmsCodelabControllerTest {

}
