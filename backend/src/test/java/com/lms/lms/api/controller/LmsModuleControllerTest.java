package com.lms.lms.api.controller;

import com.lms.lms.domain.LmsModule;
import com.lms.lms.repository.LmsModuleRepository;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class LmsModuleControllerTest extends IntegrationTestBase {
    @LocalServerPort
    private int port;
    @MockitoBean(name = "jwtDecoderByIssuerUri")
    private JwtDecoder jwtDecoder;
    @Value("${keycloak.admin.client-id}")
    private String clientId;
    @Autowired
    private LmsModuleRepository moduleRepository;
    @Autowired
    private JdbcTemplate jdbc;

    private final List<Long> moduleIds = new ArrayList<>();
    private long moduleId;
    private long initialSubModuleCount;
    private String path;

    @BeforeEach
    void setUp() {
        moduleId = createModule("Java Fundamentals");
        path = "/modules/" + moduleId + "/submodules";
        initialSubModuleCount = countSubModules();
    }

    @AfterEach
    void cleanUp() {
        // HTTP requests commit in a different thread, so clean up our own rows explicitly.
        List<Long> subModuleIds = new ArrayList<>();
        for (Long id : moduleIds) {
            subModuleIds.addAll(linkedSubModules(id));
            jdbc.update("delete from lms.lms_module_sub_modules where module_id = ?", id);
        }
        for (Long id : subModuleIds) {
            jdbc.update("delete from lms.lms_sub_modules where id = ?", id);
        }
        for (Long id : moduleIds) {
            moduleRepository.deleteById(id);
        }
        moduleIds.clear();
    }

    private long createModule(String name) {
        LmsModule module = new LmsModule();
        module.setName(name);
        long id = moduleRepository.save(module).getId();
        moduleIds.add(id);
        return id;
    }

    private RequestSpecification request() {
        return given().port(port).contentType(ContentType.JSON);
    }

    private RequestSpecification authenticated(String... roles) {
        String token = JwtTestToken.getToken(jwtDecoder, clientId, "test@lms.com", "tester",roles);
        return request().auth().oauth2(token);
    }

    private RequestSpecification coach() {
        return authenticated("ROLE_COACH");
    }

    private List<Long> linkedSubModules(long id) {
        return jdbc.queryForList("select sub_module_id from lms.lms_module_sub_modules where module_id = ?", Long.class, id);
    }

    private long countSubModules() {
        return jdbc.queryForObject("select count(*) from lms.lms_sub_modules", Long.class);
    }

    private void assertNothingCreated() {
        assertEquals(initialSubModuleCount, countSubModules());
        assertTrue(linkedSubModules(moduleId).isEmpty());
    }

    private long createSubModule(String name) {
        long id = coach().body(Map.of("name", name))
                .when().post(path)
                .then().statusCode(201)
                .contentType(ContentType.JSON)
                .body("name", equalTo(name))
                .body("ModuleId", equalTo((int) moduleId))
                .body("subModuleId", notNullValue())
                .extract().jsonPath().getLong("subModuleId");
        assertEquals(name, jdbc.queryForObject("select name from lms.lms_sub_modules where id = ?", String.class, id));
        assertTrue(linkedSubModules(moduleId).contains(id));
        return id;
    }

    @Test
    void createSubModule_withValidRequest_returnsCreatedAndPersistsRelationship() {
        long id = createSubModule("Inheritance");
        assertEquals(List.of(id), linkedSubModules(moduleId));
        assertEquals(initialSubModuleCount + 1, countSubModules());
    }

    @Test
    void createSubModule_preservesExistingSubModules() {
        long first = createSubModule("Inheritance");
        long second = createSubModule("Polymorphism");
        assertNotEquals(first, second);
        List<Long> linked = linkedSubModules(moduleId);
        assertEquals(2, linked.size());
        assertTrue(linked.containsAll(List.of(first, second)));
        assertEquals(initialSubModuleCount + 2, countSubModules());
    }

    @Test
    void createSubModule_doesNotLinkToUnrelatedModule() {
        long otherModuleId = createModule("SQL");
        createSubModule("Inheritance");
        assertTrue(linkedSubModules(otherModuleId).isEmpty());
    }

    @Test
    void createSubModule_withNameOf100Characters_returnsCreated() {
        createSubModule("a".repeat(100));
    }

    @Test
    void createSubModule_withNameOfOneCharacter_returnsCreated() {
        createSubModule("a");
    }

    @Test
    void createSubModule_withMissingModule_returnsNotFound() {
        coach().body(Map.of("name", "Inheritance"))
                .post("/modules/-1/submodules").then().statusCode(404)
                .body(equalTo("Module not found."));
        assertNothingCreated();
    }

    @Test
    void createSubModule_asStudent_returnsForbidden() {
        authenticated("ROLE_STUDENT").body(Map.of("name", "Inheritance"))
                .post(path).then().statusCode(403);
        assertNothingCreated();
    }

    @Test
    void createSubModule_withoutRoles_returnsForbidden() {
        authenticated().body(Map.of("name", "Inheritance"))
                .post(path).then().statusCode(403);
        assertNothingCreated();
    }

    @Test
    void createSubModule_withoutToken_returnsUnauthorized() {
        request().body(Map.of("name", "Inheritance"))
                .post(path).then().statusCode(401);
        assertNothingCreated();
    }

    @Test
    void createSubModule_withoutRequestBody_returnsBadRequest() {
        coach().post(path).then().statusCode(400);
        assertNothingCreated();
    }

    @Test
    void createSubModule_withMalformedJson_returnsBadRequest() {
        coach().body("{\"name\":").post(path).then().statusCode(400);
        assertNothingCreated();
    }

    @Test
    void createSubModule_withNonNumericModuleId_returnsBadRequest() {
        coach().body(Map.of("name", "Inheritance"))
                .post("/modules/abc/submodules").then().statusCode(400);
        assertNothingCreated();
    }

    @Test
    void createSubModule_withUnsupportedContentType_returnsUnsupportedMediaType() {
        coach().contentType(ContentType.TEXT).body("Inheritance")
                .post(path).then().statusCode(415);
        assertNothingCreated();
    }

    @Test
    void createSubModule_withMissingName_returnsBadRequest() {
        coach().body("{}").post(path).then().statusCode(400);
        assertNothingCreated();
    }

    @Test
    void createSubModule_withNullName_returnsBadRequest() {
        coach().body("{\"name\":null}").post(path).then().statusCode(400);
        assertNothingCreated();
    }

    @Test
    void createSubModule_withEmptyName_returnsBadRequest() {
        coach().body(Map.of("name", "")).post(path).then().statusCode(400);
        assertNothingCreated();
    }

    @Test
    void createSubModule_withWhitespaceOnlyName_returnsBadRequest() {
        coach().body(Map.of("name", "   ")).post(path).then().statusCode(400);
        assertNothingCreated();
    }

    @Test
    void createSubModule_withNameLongerThan100Characters_returnsBadRequest() {
        coach().body(Map.of("name", "a".repeat(101))).post(path).then().statusCode(400);
        assertNothingCreated();
    }
}