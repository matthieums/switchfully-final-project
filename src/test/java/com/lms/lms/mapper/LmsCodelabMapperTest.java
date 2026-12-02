package com.lms.lms.mapper;

import com.lms.lms.api.dto.CodelabResponse;
import com.lms.lms.domain.LmsCodelab;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LmsCodelabMapperTest {
    @Test
    void shouldMapCodelabToDto() {
        // Arrange
        LmsCodelab lmsCodelab = new LmsCodelab("Java", "An introduction to Java");

        // Act
        CodelabResponse response = LmsCodelabMapper.toResponse(lmsCodelab);

        // Assert
        assertThat(response.name()).isEqualTo("Java");
        assertThat(response.description()).isEqualTo("An introduction to Java");
    }

}