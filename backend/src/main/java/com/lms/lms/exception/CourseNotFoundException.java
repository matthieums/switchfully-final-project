package com.lms.lms.exception;

public class CourseNotFoundException extends NotFoundException {
    public CourseNotFoundException() {
        super("Course not found.");
    }
}