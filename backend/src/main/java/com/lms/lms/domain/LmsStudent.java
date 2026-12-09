package com.lms.lms.domain;

import jakarta.annotation.Nullable;
import jakarta.persistence.*;

@Entity
@Table(name = "lms_students", schema = "lms")
public class LmsStudent {
    @Id
    @Column(name = "user_id", nullable = false)
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.EAGER, optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "user_id", nullable = false)
    private LmsUser lmsUser;

    @ManyToOne
    @JoinColumn(name = "class_id")
    @Nullable
    private LmsClass lmsClass;

    public LmsStudent(LmsUser lmsUser) {
        this.lmsUser = lmsUser;
    }

    public LmsStudent(LmsUser lmsUser, @Nullable LmsClass lmsClass) {
        this.lmsUser = lmsUser;
        this.lmsClass = lmsClass;
    }

    public LmsStudent() {

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LmsUser getLmsUser() {
        return lmsUser;
    }

    @Nullable
    public LmsClass getLmsClass() {
        return lmsClass;
    }

    public void setLmsClass(@Nullable LmsClass lmsClass) {
        this.lmsClass = lmsClass;
    }
}