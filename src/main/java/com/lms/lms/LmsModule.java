package com.lms.lms;

import com.lms.lms.domain.LmsSubmodule;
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
            schema = "lms",
            name = "lms_module_sub_modules",
            joinColumns = @JoinColumn(name = "lms_module_id"),
            inverseJoinColumns = @JoinColumn(name = "lms_sub_module_id")
    )
    private Set<LmsSubmodule> subModules = new HashSet<>();

    protected LmsModule(){}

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

}