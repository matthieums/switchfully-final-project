package com.lms.lms.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "lms_progress", schema = "lms")
public class LmsProgress {
    @EmbeddedId
    private LmsProgressId id;

    @MapsId("studentId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private LmsStudent student;

    @MapsId("codelabId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codelab_id", nullable = false)
    private LmsCodelab codelab;

    @Size(max = 20)
    @NotNull
    @ColumnDefault("'NOT_STARTED'")
    @Column(name = "progress", nullable = false, length = 20)
    private String progress;

    public LmsProgressId getId() {
        return id;
    }

    public void setId(LmsProgressId id) {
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

    public String getProgress() {
        return progress;
    }

    public void setProgress(String progress) {
        this.progress = progress;
    }

    public Long getStudentId() {
        return id.getStudentId();
    }

    public Long getCodelabId() {
        return id.getCodelabId();
    }

}