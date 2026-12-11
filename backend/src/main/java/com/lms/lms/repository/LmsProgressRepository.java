package com.lms.lms.repository;

import com.lms.lms.domain.LmsProgress;
import com.lms.lms.domain.LmsProgressId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LmsProgressRepository extends JpaRepository<LmsProgress, LmsProgressId> {
}
