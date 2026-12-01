package com.lms.lms.api.controller;

import com.lms.lms.api.dto.LmsCreateSubModuleRequest;
import com.lms.lms.api.dto.LmsSubModuleResponse;
import com.lms.lms.service.LmsModuleService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class LmsModuleControllerTest {

    @Mock
    private LmsModuleService lmsModuleService;

    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        // Standalone MockMvc tests the controller without starting PostgreSQL or Keycloak.
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new LmsModuleController(lmsModuleService))
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {
        validator.close();
    }

    @Test
    void createSubModule_withValidRequest_returnsCreated() throws Exception {
        LmsCreateSubModuleRequest request = new LmsCreateSubModuleRequest("Inheritance");
        LmsSubModuleResponse response = new LmsSubModuleResponse(12L, 5L, "Inheritance");
        when(lmsModuleService.createSubModule(5L, request)).thenReturn(response);

        mockMvc.perform(post("/modules/5/submodules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Inheritance\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.subModuleId").value(12))
                .andExpect(jsonPath("$.ModuleId").value(5))
                .andExpect(jsonPath("$.name").value("Inheritance"));

        verify(lmsModuleService).createSubModule(5L, request);
    }

    @Test
    void createSubModule_withNameOf100Characters_returnsCreated() throws Exception {
        String name = "a".repeat(100);
        LmsCreateSubModuleRequest request = new LmsCreateSubModuleRequest(name);
        when(lmsModuleService.createSubModule(5L, request))
                .thenReturn(new LmsSubModuleResponse(12L, 5L, name));

        mockMvc.perform(post("/modules/5/submodules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated());

        verify(lmsModuleService).createSubModule(5L, request);
    }

    @Test
    void createSubModule_withoutRequestBody_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/modules/5/submodules")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lmsModuleService);
    }

    @Test
    void createSubModule_withMalformedJson_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/modules/5/submodules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lmsModuleService);
    }

    @Test
    void createSubModule_withNonNumericModuleId_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/modules/abc/submodules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Inheritance\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lmsModuleService);
    }

    @Test
    void createSubModule_withUnsupportedContentType_returnsUnsupportedMediaType() throws Exception {
        mockMvc.perform(post("/modules/5/submodules")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Inheritance"))
                .andExpect(status().isUnsupportedMediaType());

        verifyNoInteractions(lmsModuleService);
    }

    // These five regression tests describe intended request validation.
    // They will expose the missing @Valid on the request body and missing name constraints.

    @Test
    void createSubModule_withMissingName_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/modules/5/submodules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lmsModuleService);
    }

    @Test
    void createSubModule_withNullName_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/modules/5/submodules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":null}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lmsModuleService);
    }

    @Test
    void createSubModule_withEmptyName_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/modules/5/submodules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lmsModuleService);
    }

    @Test
    void createSubModule_withWhitespaceOnlyName_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/modules/5/submodules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"   \"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lmsModuleService);
    }

    @Test
    void createSubModule_withNameLongerThan100Characters_returnsBadRequest() throws Exception {
        String name = "a".repeat(101);

        mockMvc.perform(post("/modules/5/submodules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lmsModuleService);
    }
}
