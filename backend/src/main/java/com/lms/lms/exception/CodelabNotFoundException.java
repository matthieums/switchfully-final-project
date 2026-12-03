package com.lms.lms.exception;


public class CodelabNotFoundException extends NotFoundException {
    public CodelabNotFoundException() {
        super("Course not found.");
    }
}
