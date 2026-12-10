package com.lms.lms.repository;

import com.lms.lms.api.dto.LmsCoachResponse;
import com.lms.lms.domain.LmsCoach;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LmsCoachRepository extends JpaRepository<LmsCoach, Long> {
    List<LmsCoach> findByLmsClasses_Id(Long classId);

    List<LmsCoach> id(Long id);
}
