package com.lms.lms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class LmsProgressId implements Serializable {
    @Serial
    private static final long serialVersionUID = 3500955493462484369L;
    @NotNull
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @NotNull
    @Column(name = "codelab_id", nullable = false)
    private Long codelabId;

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getCodelabId() {
        return codelabId;
    }

    public void setCodelabId(Long codelabId) {
        this.codelabId = codelabId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LmsProgressId entity = (LmsProgressId) o;
        return Objects.equals(this.studentId, entity.studentId) &&
                Objects.equals(this.codelabId, entity.codelabId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, codelabId);
    }
}