package com.lms.lms.repository;

import com.lms.lms.api.dto.GroupedProgressCounts;
import com.lms.lms.api.dto.ProgressCounts;
import com.lms.lms.domain.LmsCourse;
import com.lms.lms.enums.ProgressStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LmsCourseRepository extends JpaRepository<LmsCourse, Long> {
    @EntityGraph(attributePaths = {"modules"})
    Optional<LmsCourse> findWithModulesById(Long id);
}
