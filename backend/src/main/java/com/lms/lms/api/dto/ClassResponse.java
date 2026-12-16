package com.lms.lms.api.dto;

public class ClassResponse {
    private Long id;
    private String name;
    private LmsCourseResponse course;

    public ClassResponse() {
    }

    public ClassResponse withId(Long id) {
        this.id = id;
        return this;
    }

    public ClassResponse withoutId() {
            this.id = null;
            return this;
    }

    public ClassResponse withName(String name) {
        this.name = name;
        return this;
    }

    public ClassResponse withCourse(LmsCourseResponse course) {
            this.course = course;
            return this;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LmsCourseResponse getCourse() {
        return course;
    }
}
