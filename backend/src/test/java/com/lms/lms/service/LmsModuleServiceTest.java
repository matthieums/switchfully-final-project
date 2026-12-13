package com.lms.lms.service;

import com.lms.lms.api.dto.LmsCreateSubModuleRequest;
import com.lms.lms.api.dto.LmsSubModuleResponse;
import com.lms.lms.domain.LmsModule;
import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.mapper.LmsModuleMapper;
import com.lms.lms.repository.LmsModuleRepository;
import com.lms.lms.repository.LmsSubModuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LmsModuleServiceTest {

    @Mock
    private LmsModuleRepository lmsModuleRepository;

    @Mock
    private LmsSubModuleRepository lmsSubModuleRepository;

    @Mock
    private LmsSubModuleService lmsSubModuleService;

    @Mock
    private LmsCourseService lmsCourseService;

    @Mock
    private LmsModuleMapper lmsModuleMapper;

    private LmsModuleService lmsModuleService;

    @BeforeEach
    void setUp() {
        lmsModuleService = new LmsModuleService(lmsModuleRepository, lmsSubModuleService, lmsCourseService, lmsModuleMapper, lmsSubModuleRepository);
    }

    @Test
    void createSubModule_savesAndLinksSubModuleAndReturnsResponse() {
        LmsModule module = new LmsModule();
        module.setId(5L);
        module.setName("Java Fundamentals");
        LmsCreateSubModuleRequest request = new LmsCreateSubModuleRequest("Inheritance");

        when(lmsModuleRepository.findById(5L)).thenReturn(Optional.of(module));
        // Simulate the database assigning an ID when the sub-module is saved.
        doAnswer(invocation -> {
            LmsSubModule subModule = invocation.getArgument(0);
            subModule.setId(12L);
            return null;
        }).when(lmsSubModuleService).save(any(LmsSubModule.class));

        LmsSubModuleResponse response = lmsModuleService.createSubModule(5L, request);

        ArgumentCaptor<LmsSubModule> captor = ArgumentCaptor.forClass(LmsSubModule.class);
        verify(lmsSubModuleService).save(captor.capture());
        LmsSubModule savedSubModule = captor.getValue();

        assertEquals("Inheritance", savedSubModule.getName());
        assertEquals(1, module.getSubModules().size());
        assertTrue(module.getSubModules().contains(savedSubModule));
        assertEquals(new LmsSubModuleResponse(12L, 5L, "Inheritance"), response);
        verify(lmsModuleRepository).findById(5L);
    }

    @Test
    void createSubModule_whenModuleDoesNotExist_throwsAndDoesNotSave() {
        LmsCreateSubModuleRequest request = new LmsCreateSubModuleRequest("Inheritance");
        when(lmsModuleRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> lmsModuleService.createSubModule(99L, request));

        assertEquals("Module not found.", exception.getMessage());
        verifyNoInteractions(lmsSubModuleService);
    }

    @Test
    void createSubModule_whenSavingFails_doesNotLinkSubModule() {
        LmsModule module = new LmsModule();
        module.setId(5L);
        LmsCreateSubModuleRequest request = new LmsCreateSubModuleRequest("Inheritance");
        when(lmsModuleRepository.findById(5L)).thenReturn(Optional.of(module));
        RuntimeException failure = new RuntimeException("Save failed");
        doThrow(failure).when(lmsSubModuleService).save(any(LmsSubModule.class));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> lmsModuleService.createSubModule(5L, request));

        assertSame(failure, exception);
        assertTrue(module.getSubModules().isEmpty());
    }
}
