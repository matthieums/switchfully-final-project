package com.lms.lms.mapper;

import com.lms.lms.api.dto.CodelabCreatedResponse;
import com.lms.lms.domain.LmsCodelab;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LmsCodelabMapperTest {

    LmsCodelabMapper lmsCodelabMapper;

    public LmsCodelabMapperTest(LmsCodelabMapper lmsCodelabMapper) {
        this.lmsCodelabMapper = lmsCodelabMapper;
    }

    @Test
    void shouldMapCodelabToDto() {
        // Arrange
        LmsCodelab lmsCodelab = new LmsCodelab("Java", "An introduction to Java");

        // Act
        CodelabCreatedResponse response = lmsCodelabMapper.toCreatedResponse(lmsCodelab);

        // Assert
        assertThat(response.name()).isEqualTo("Java");
        assertThat(response.description()).isEqualTo("An introduction to Java");
    }
}