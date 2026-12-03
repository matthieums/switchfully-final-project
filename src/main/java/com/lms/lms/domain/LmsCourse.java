package com.lms.lms.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "lms_courses", schema = "lms")
public class LmsCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    // Owning side of lms_course_modules
    @ManyToMany
    @JoinTable(
            name = "lms_course_modules",
            schema = "lms",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "module_id")
    )
    private final Set<LmsModule> modules = new HashSet<>();

    public LmsCourse() {
        // required by JPA
    }

    public LmsCourse(String name) {           // COU-1
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {        // COU-2
        this.name = name;
    }

    public void addModule(LmsModule module) { // MOD-1
        modules.add(module);
    }

    public void removeModule(LmsModule module) {
        modules.remove(module);
    }

    public Set<LmsModule> getModules() {
        return Set.copyOf(modules);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LmsCourse other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}