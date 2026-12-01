package com.lms.lms.domain;

import jakarta.persistence.*;

import java.util.Optional;

@Entity
@Table(name = "LMS_CLASSES")
public class LmsClass {

    @Id
    @Column(name = "ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NAME", nullable = false)
    private String name;

    @ManyToOne
    @JoinColumn(name = "COURSE_ID")
    private LmsCourse course;


    public LmsClass() {
    }

    public LmsClass(String name, LmsCourse course) {
        this.name = name;
        this.course = course;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LmsCourse getCourse() {
        return course;
    }

    public Long getCourseId() {
        return Optional.ofNullable(this.getCourse())
                .map(LmsCourse::getId)
                .orElse(null);
    }

    @Override
    public String toString() {
        return "LmsClass{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", courseId=" + (course != null ? course.getId() : null) +
                '}';
    }
}
