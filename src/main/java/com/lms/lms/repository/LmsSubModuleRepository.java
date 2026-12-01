package com.lms.lms.repository;

import com.lms.lms.domain.LmsSubModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LmsSubModuleRepository extends JpaRepository<LmsSubModule, Long> {

}
