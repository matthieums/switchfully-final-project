package com.lms.lms.service;

import com.lms.lms.api.dto.CodelabCreateRequest;
import com.lms.lms.api.dto.CodelabResponse;
import com.lms.lms.domain.LmsCodelab;
import com.lms.lms.mapper.LmsCodelabMapper;
import com.lms.lms.repository.LmsCodelabRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
        CodelabResponse response = codelabService.createCodelab(request);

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
}
