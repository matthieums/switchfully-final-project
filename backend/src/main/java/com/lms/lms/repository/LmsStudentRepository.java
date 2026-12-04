package com.lms.lms.repository;

import com.lms.lms.domain.LmsStudent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LmsStudentRepository extends JpaRepository<LmsStudent,Long> {

}
