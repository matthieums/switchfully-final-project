package com.lms.lms.repository;

import com.lms.lms.domain.LmsCodelab;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LmsCodelabRepository extends JpaRepository<LmsCodelab, Long> {
    boolean existsByName(String name);
}
