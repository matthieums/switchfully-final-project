package com.lms.lms.domain;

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
    private LmsUser lmsUsers;

    @ManyToOne
    @JoinColumn(name = "class_id")
    private LmsClass classField;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LmsUser getLmsUsers() {
        return lmsUsers;
    }

    public void setLmsUsers(LmsUser lmsUsers) {
        this.lmsUsers = lmsUsers;
    }

    public LmsClass getClassField() {
        return classField;
    }

    public void setClassField(LmsClass classField) {
        this.classField = classField;
    }


}