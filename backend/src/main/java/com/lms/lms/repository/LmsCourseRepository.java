package com.lms.lms.repository;

import com.lms.lms.domain.LmsCourse;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LmsCourseRepository extends JpaRepository<LmsCourse, Long> {
}
