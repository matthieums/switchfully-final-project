package com.lms.lms.exception;

public class CoachNotFoundException extends NotFoundException {
    public CoachNotFoundException() {
        super("Coach not found");
    }
}
