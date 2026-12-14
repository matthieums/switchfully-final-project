package com.lms.lms.repository;

import com.lms.lms.domain.LmsClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LmsClassRepository extends JpaRepository<LmsClass, Long> {
    @Query("select c from LmsClass c join c.coaches co where co.id = :coachId order by c.name")
    List<LmsClass> findByCoachId(@Param("coachId") Long coachId);

    @Query("select s.lmsClass from LmsStudent s where s.id = :studentId and s.lmsClass is not null")
    List<LmsClass> findByStudentId(@Param("studentId") Long studentId);
}
