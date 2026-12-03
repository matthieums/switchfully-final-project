package com.lms.lms.service;

import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabCreatedResponse;
import com.lms.lms.api.dto.CodelabUpdateRequest;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.exception.CodelabNotFoundException;
import com.lms.lms.mapper.LmsCodelabMapper;
import com.lms.lms.repository.LmsCodelabRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LmsCodelabServiceTest {

    @Mock
    private LmsCodelabRepository codeLabRepositoryLms;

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
        CodelabUpdateRequest request = new CodelabUpdateRequest("Updated Java", "Advanced Java concepts");

        when(codeLabRepositoryLms.findById(codelabId)).thenReturn(Optional.of(existingCodelab));
        when(codeLabRepositoryLms.save(any(LmsCodelab.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CodelabCreatedResponse response = codelabService.update(codelabId, request);

        // Assert
        assertThat(response.name()).isEqualTo("Updated Java");
        assertThat(response.description()).isEqualTo("Advanced Java concepts");
        verify(codeLabRepositoryLms).findById(codelabId);
        verify(codeLabRepositoryLms).save(argThat(updatedCodelab ->
                updatedCodelab.getId().equals(codelabId)
                        && updatedCodelab.getName().equals("Updated Java")
                        && updatedCodelab.getDescription().equals("Advanced Java concepts")
        ));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentCodelab() {
        // Arrange
        Long nonExistentId = 99L;
        CodelabUpdateRequest request = new CodelabUpdateRequest("Updated Java", "Advanced Java concepts");

        when(codeLabRepositoryLms.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> codelabService.update(nonExistentId, request))
                .isInstanceOf(CodelabNotFoundException.class);

        verify(codeLabRepositoryLms).findById(nonExistentId);
        verify(codeLabRepositoryLms, never()).save(any(LmsCodelab.class));
    }


}
