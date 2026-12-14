package com.lms.lms.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "lms_modules", schema = "lms")
public class LmsModule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 100)
    @NotNull
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @ManyToMany
    @JoinTable(
            name = "lms_module_sub_modules",
            schema = "lms",
            joinColumns = @JoinColumn(name = "module_id"),
            inverseJoinColumns = @JoinColumn(name = "sub_module_id")
    )
    private final Set<LmsSubModule> subModules = new HashSet<>();

    public LmsModule() {
    }

    public LmsModule(String name) {
        this.name = name;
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

    public Set<LmsSubModule> getSubModules() {
        return subModules;
    }

    public void add(LmsSubModule subModule) {
        this.subModules.add(subModule);
    }

    public void removeSubModule(LmsSubModule subModule) {
        subModules.remove(subModule);
    }
}