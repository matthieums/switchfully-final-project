package com.lms.lms.service;

import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabCreatedResponse;
import com.lms.lms.api.dto.CodelabUpdateRequest;
import com.lms.lms.api.dto.CodelabUpdatedResponse;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.domain.LmsSubModule;
import com.lms.lms.exception.CodelabNotFoundException;
import com.lms.lms.mapper.LmsCodelabMapper;
import com.lms.lms.repository.LmsCodelabRepository;
import com.lms.lms.repository.LmsSubModuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LmsCodelabServiceTest {

    @Mock
    private LmsCodelabRepository codeLabRepositoryLms;

    @Mock
    private LmsSubModuleRepository lmsSubModuleRepository; // Toegevoegd!

    @Spy
    private LmsCodelabMapper lmsCodelabMapper = new LmsCodelabMapper();

    @InjectMocks
    private LmsCodelabService codelabService;

    @Test
    void shouldCreateCodelab() {
        // Arrange
        String codelabName = "Java";
        String codelabDescription = "An introduction to Java";
        CodelabCreateRequest request = new CodelabCreateRequest(codelabName, codelabDescription);

        when(codeLabRepositoryLms.save(any(LmsCodelab.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CodelabCreatedResponse response = codelabService.createCodelab(request);

        // Assert
        assertThat(response.name()).isEqualTo(codelabName);
        assertThat(response.description()).isEqualTo(codelabDescription);
        verify(codeLabRepositoryLms).save(any(LmsCodelab.class));
    }

    @Test
    void shouldSaveCodelabWithCorrectNameAndDescription() {
        // Arrange
        String codelabName = "Java";
        String codelabDescription = "An introduction to Java";
        CodelabCreateRequest request = new CodelabCreateRequest(codelabName, codelabDescription);

        when(codeLabRepositoryLms.save(any(LmsCodelab.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        codelabService.createCodelab(request);

        // Assert
        verify(codeLabRepositoryLms).save(argThat(savedCodelab ->
                savedCodelab.getName().equals(codelabName)
                        && savedCodelab.getDescription().equals(codelabDescription)
        ));
    }

    @Test
    void shouldUpdateCodelab() {
        // Arrange
        Long codelabId = 1L;
        LmsCodelab existingCodelab = new LmsCodelab("Old Name", "Old Description");
        existingCodelab.setId(codelabId);

        LmsSubModule subModule = new LmsSubModule();
        subModule.setId(10L);
        subModule.setName("Spring Boot");

        CodelabUpdateRequest request = new CodelabUpdateRequest("Updated Java", "Advanced Java concepts", Set.of(10L));

        when(codeLabRepositoryLms.findById(codelabId)).thenReturn(Optional.of(existingCodelab));
        when(lmsSubModuleRepository.findAllById(Set.of(10L))).thenReturn(List.of(subModule));

        // Act
        CodelabUpdatedResponse response = codelabService.update(codelabId, request);

        // Assert
        assertThat(response.id()).isEqualTo(codelabId);
        assertThat(response.name()).isEqualTo("Updated Java");
        assertThat(response.description()).isEqualTo("Advanced Java concepts");
        assertThat(response.subModules()).hasSize(1);

        // Controleer dat de entiteit zelf ook daadwerkelijk is bijgewerkt
        assertThat(existingCodelab.getName()).isEqualTo("Updated Java");
        assertThat(existingCodelab.getSubModules()).containsExactly(subModule);

        verify(codeLabRepositoryLms).findById(codelabId);
        verify(lmsSubModuleRepository).findAllById(Set.of(10L));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentCodelab() {
        // Arrange
        Long nonExistentId = 99L;
        CodelabUpdateRequest request = new CodelabUpdateRequest("Updated Java", "Advanced Java concepts", Set.of());

        when(codeLabRepositoryLms.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> codelabService.update(nonExistentId, request))
                .isInstanceOf(CodelabNotFoundException.class);

        verify(codeLabRepositoryLms).findById(nonExistentId);
        verify(codeLabRepositoryLms, never()).save(any(LmsCodelab.class));
    }
}

