package com.lms.lms.service;

import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.repository.LmsModuleRepository;
import com.lms.lms.repository.LmsSubModuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LmsSubModuleServiceTest {

    @Mock
    private LmsSubModuleRepository lmsSubModuleRepository;

    private LmsSubModuleService lmsSubModuleService;

    private LmsModuleRepository lmsModuleRepository;

    private StudentAccessService studentAccessService;

    @BeforeEach
    void setUp() {
        lmsSubModuleService = new LmsSubModuleService(lmsSubModuleRepository, lmsModuleRepository, studentAccessService);
    }

    @Test
    void save_savesSubModuleUsingRepository() {
        LmsSubModule subModule = new LmsSubModule();
        subModule.setName("Inheritance");
        when(lmsSubModuleRepository.save(subModule)).thenReturn(subModule);

        lmsSubModuleService.save(subModule);

        verify(lmsSubModuleRepository).save(subModule);
    }

    @Test
    void save_whenRepositoryFails_propagatesException() {
        LmsSubModule subModule = new LmsSubModule();
        subModule.setName("Inheritance");
        RuntimeException failure = new RuntimeException("Save failed");
        when(lmsSubModuleRepository.save(subModule)).thenThrow(failure);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> lmsSubModuleService.save(subModule));

        assertSame(failure, exception);
    }
}
