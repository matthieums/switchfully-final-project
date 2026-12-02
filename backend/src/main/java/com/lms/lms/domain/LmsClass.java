package com.lms.lms.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Entity
@Table(name = "lms_classes", schema = "lms")
public class LmsClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 100)
    @NotNull
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private LmsCourse course;

<<<<<<< HEAD:backend/src/main/java/com/lms/lms/domain/LmsClass.java
<<<<<<< HEAD:backend/src/main/java/com/lms/lms/domain/LmsClass.java
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "lms_class_coaches",
            schema = "lms",
            joinColumns = @JoinColumn(name = "class_id"),
            inverseJoinColumns = @JoinColumn(name = "coach_id")
    )
    private Set<LmsCoach> coaches = new HashSet<>();

=======
>>>>>>> 8616a71 (commit before rebase):src/main/java/com/lms/lms/domain/LmsClass.java
    public LmsClass() {
    }

    public LmsClass(String name, LmsCourse course) {
        this.name = name;
        this.course = course;
    }

<<<<<<< HEAD:backend/src/main/java/com/lms/lms/domain/LmsClass.java
=======
>>>>>>> ec975bf (finished backend):src/main/java/com/lms/lms/domain/LmsClass.java
=======
>>>>>>> 8616a71 (commit before rebase):src/main/java/com/lms/lms/domain/LmsClass.java
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LmsCourse getCourse() {
        return course;
    }

    public void setCourse(LmsCourse course) {
        this.course = course;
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

    @Override
    public String toString() {
        return "LmsClass{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", courseId=" + (course != null ? course.getId() : null) +
                '}';
    }
}