package com.lms.lms.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "lms_sub_modules", schema = "lms")
public class LmsSubModule {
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
            name = "lms_sub_module_codelabs",
            schema = "lms",
            joinColumns = @JoinColumn(name = "sub_module_id"),
            inverseJoinColumns = @JoinColumn(name = "codelab_id")
    )
    private final Set<LmsCodelab> codelabs = new HashSet<>();

    public LmsSubModule(){}

    public LmsSubModule(String name){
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

    public Set<LmsCodelab> getCodelabs() {
        return codelabs;
    }

    public void remove(LmsCodelab codelab) {
        this.codelabs.remove(codelab);
    }

    public void addCodelab(LmsCodelab codelab){
        this.codelabs.add(codelab);
    }
}