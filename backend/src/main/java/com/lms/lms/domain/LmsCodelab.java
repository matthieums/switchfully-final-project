package com.lms.lms.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "lms_codelabs", schema = "lms")
public class LmsCodelab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 100)
    @NotNull
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "lms_sub_module_codelabs",
            schema = "lms",
            joinColumns = @JoinColumn(name = "codelab_id"),
            inverseJoinColumns = @JoinColumn(name = "sub_module_id")
    )
    private Set<LmsSubModule> subModules = new HashSet<>();

    public LmsCodelab() {
    }

    public LmsCodelab(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public void addSubModule(LmsSubModule subModule) {
        this.subModules.add(subModule);
        //TODO  subModule.getCodelabs().add(this);
    }

    public void removeSubModule(LmsSubModule subModule) {
        this.subModules.remove(subModule);
        //TODO   subModule.getCodelabs().remove(this);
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<LmsSubModule> getSubModules() {
        return subModules;
    }

    public void updateSubModules(Set<LmsSubModule> newSubModules) {
        new HashSet<>(this.subModules).forEach(existing -> {
            if (!newSubModules.contains(existing)) {
                removeSubModule(existing);
            }
        });

        newSubModules.forEach(newSub -> {
            if (!this.subModules.contains(newSub)) {
                addSubModule(newSub);
            }
        });
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LmsCodelab that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
