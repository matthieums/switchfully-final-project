package com.lms.lms.api.dto;

import java.util.List;

public record LmsCourseDetails(
        Long id,
        String name,
        List<Module> modules
) {
    public record Module(
            Long id,
            String name,
            List<Submodule> submodules
    ) {}

    public record Submodule(
            Long id,
            String name,
            List<Codelab> codelabs
    ) {}

    public record Codelab(
            Long id,
            String name
    ) {}
}