package com.lms.lms.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lms_codelab_comments", schema = "lms")
public class LmsCodelabComment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private LmsStudent student;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codelab_id", nullable = false)
    private LmsCodelab codelab;

    @NotNull
    @Column(name = "comment", nullable = false)
    private String comment;

    @NotNull
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public LmsCodelabComment() {
    }

    public LmsCodelabComment(LmsStudent student, LmsCodelab codelab, String comment) {
        this.student = student;
        this.codelab = codelab;
        this.comment = comment;
        this.createdAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LmsStudent getStudent() {
        return student;
    }

    public void setStudent(LmsStudent student) {
        this.student = student;
    }

    public LmsCodelab getCodelab() {
        return codelab;
    }

    public void setCodelab(LmsCodelab codelab) {
        this.codelab = codelab;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}