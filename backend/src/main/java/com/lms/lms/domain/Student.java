package com.lms.lms.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "lms_students", schema = "lms")
@PrimaryKeyJoinColumn(name = "user_id")
public class Student extends User {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    private LmsClass lmsClass; // nullable: a student can have no class yet

    public LmsClass getLmsClass() {
        return lmsClass;
    }
}
