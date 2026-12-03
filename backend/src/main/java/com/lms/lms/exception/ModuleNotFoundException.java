package com.lms.lms.exception;

public class ModuleNotFoundException extends NotFoundException {
    public ModuleNotFoundException() {
        super("Module not found.");
    }
}
