package com.lms.lms.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "LMS_COURSES")
public class LmsCourse {

    @Id
    @Column(name = "ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "NAME", nullable = false)
    private String name;

    public LmsCourse(String name) {
        this.name = name;
    }

    public LmsCourse() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
