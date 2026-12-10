package com.lms.lms.repository;

import com.lms.lms.domain.LmsCourse;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LmsCourseRepository extends JpaRepository<LmsCourse, Long> {
    @EntityGraph(attributePaths = {"modules"})
    Optional<LmsCourse> findWithModulesById(Long id);
}
