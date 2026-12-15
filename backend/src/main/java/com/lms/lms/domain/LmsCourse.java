package com.lms.lms.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    @Size(max = 100)
    @NotNull
    @NotBlank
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

    public LmsCourse(String name) {
        this.name = name;
    }

    public LmsCourse() {
    }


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

    public void addModule(LmsModule module) { // MOD-1
        modules.add(module);
    }

    public Set<LmsModule> getModules() {
        return Set.copyOf(modules);
    }

    public void removeModule(LmsModule module) {
        modules.remove(module);
    }
}