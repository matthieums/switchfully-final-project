package com.lms.lms.domain;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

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

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "lms_class_coaches",
            schema = "lms",
            joinColumns = @JoinColumn(name = "class_id"),
            inverseJoinColumns = @JoinColumn(name = "coach_id")
    )
    private Set<LmsCoach> coaches = new HashSet<>();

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

    public void addCoach(LmsCoach coach) {
        this.coaches.add(coach);
    }

    public Set<LmsCoach> getCoaches() {
        return coaches;
    }

    public LmsCoach getPrimaryCoach() {
//        "Primary coach" refers to the coach used during the creation
//        of the class
        return coaches.stream()
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException("Class has no assigned coach")
                );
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
