package com.lms.lms.repository;

import com.lms.lms.domain.LmsStudent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LmsStudentRepository extends JpaRepository<LmsStudent,Long> {
    List<LmsStudent> findLmsStudentsByLmsClassId(Long lmsClassId);
}
