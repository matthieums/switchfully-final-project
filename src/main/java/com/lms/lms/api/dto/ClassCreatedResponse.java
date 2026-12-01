package com.lms.lms.api.dto;

public class ClassResponse {
    private Long id;
    private String name;
    private Long courseId;
    private Long coachId;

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

    public ClassResponse withCourseId(Long id) {
            this.courseId = id;
            return this;
    }

    public ClassResponse withCoach(Long coachId) {
        return null;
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

}
