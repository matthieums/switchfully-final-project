package com.lms.lms.exception;

public class LmsClassNotFoundException extends NotFoundException{
    public LmsClassNotFoundException() {
        super("Class not found.");
    }
}
