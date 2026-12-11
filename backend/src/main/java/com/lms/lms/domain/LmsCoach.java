package com.lms.lms.domain;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "lms_coaches", schema = "lms")
public class LmsCoach {
    @Id
    @Column(name = "user_id", nullable = false)
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.EAGER, optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "user_id", nullable = false)
    private LmsUser lmsUsers;

    @ManyToMany(mappedBy = "coaches")
    private Set<LmsClass> lmsClasses = new HashSet<>();

    public LmsCoach(CoachBuilder builder) {
        this.id = builder.id;
        this.lmsUsers = builder.lmsUsers;
    }

    public LmsCoach() {
    }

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

    public static class CoachBuilder {
        private Long id;
        private LmsUser lmsUsers;
        
        public LmsCoach build() { return new LmsCoach(this); }

        public CoachBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public CoachBuilder withUser(LmsUser user) {
            this.lmsUsers = user;
            return this;
        }
    }

    public Set<LmsClass> getLmsClasses() {
        return lmsClasses;
    }
}