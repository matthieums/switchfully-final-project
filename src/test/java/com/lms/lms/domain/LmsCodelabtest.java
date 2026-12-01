package com.lms.lms.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LmsCodelabTest {

    @Test
    void constructor_ShouldSetNameAndDescription_AndLeaveIdNull() {
        String expectedName = "Spring Boot Basics";
        String expectedDescription = "Learn how to build REST APIs.";
        LmsCodelab codelab = new LmsCodelab(expectedName, expectedDescription);
        assertNull(codelab.getId(), "ID should be null before persistence");
        assertEquals(expectedName, codelab.getName());
        assertEquals(expectedDescription, codelab.getDescription());
    }

    @Test
    void constructor_ShouldAllowNullValues() {
        LmsCodelab codelab = new LmsCodelab(null, null);
        assertNull(codelab.getId());
        assertNull(codelab.getName());
        assertNull(codelab.getDescription());
    }

    @Test
    void protectedNoArgsConstructor_ShouldCreateEmptyInstance() {
        LmsCodelab codelab = new LmsCodelab();
        assertNull(codelab.getId());
        assertNull(codelab.getName());
        assertNull(codelab.getDescription());
    }
}