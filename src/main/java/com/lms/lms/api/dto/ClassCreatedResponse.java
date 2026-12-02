package com.lms.lms.api.dto;

public class ClassCreatedResponse {
    private Long id;
    private String name;
    private Long courseId;
    private Long coachId;

    public ClassCreatedResponse() {
    }

    public ClassCreatedResponse withId(Long id) {
        this.id = id;
        return this;
    }

    public ClassCreatedResponse withoutId() {
            this.id = null;
            return this;
    }

    public ClassCreatedResponse withName(String name) {
        this.name = name;
        return this;
    }

    public ClassCreatedResponse withCourseId(Long id) {
            this.courseId = id;
            return this;
    }

    public ClassCreatedResponse withCoachId(Long coachId) {
        this.coachId = coachId;
        return this;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getCourseId() {
        return courseId;
    }

    public Long getCoachId() {
        return coachId;
    }
}
