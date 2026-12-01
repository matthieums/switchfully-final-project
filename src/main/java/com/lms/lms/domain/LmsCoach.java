package com.lms.lms.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "lms_coaches", schema = "lms")
public class LmsCoach {
    @Id
    @Column(name = "user_id", nullable = false)
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private LmsUser lmsUsers;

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

}