package com.lms.lms.repository;

import com.lms.lms.api.dto.GroupedProgressCounts;
import com.lms.lms.api.dto.ProgressCounts;
import com.lms.lms.domain.LmsProgress;
import com.lms.lms.domain.LmsProgressId;
import com.lms.lms.enums.ProgressStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LmsProgressRepository extends JpaRepository<LmsProgress, LmsProgressId> {

    @Query("""
            select new com.lms.lms.api.dto.ProgressCounts(
            count (distinct cl.id),
            count (distinct p.codelab.id)
            )
            from LmsCourse c
            join c.modules m
            left join m.subModules sm
            left join sm.codelabs cl
            left join LmsProgress p
            on p.codelab.id = cl.id
            and p.student.id = :studentId
            and p.progress = :status
            
            where c.id = :courseId
            """)
    ProgressCounts getCourseProgressCounts(
            @Param("courseId") Long courseId,
            @Param("studentId") Long studentId,
            @Param("status") ProgressStatus status);


    @Query("""
            select new com.lms.lms.api.dto.GroupedProgressCounts(
            m.id,
            count (distinct cl.id),
            count (distinct p.codelab.id)
            )
            from LmsCourse c
            join c.modules m
            left join m.subModules sm
            left join sm.codelabs cl
            left join LmsProgress p
            on p.codelab.id = cl.id
            and p.student.id = :studentId
            and p.progress = :status
       
            where c.id = :courseId
            group by m.id
            """)
    List<GroupedProgressCounts> getModuleProgressCounts(
            @Param("courseId") Long courseId,
            @Param("studentId") Long studentId,
            @Param("status") ProgressStatus status);



    @Query("""
            select new com.lms.lms.api.dto.GroupedProgressCounts(
            sm.id,
            count (distinct cl.id),
            count (distinct p.codelab.id)
            )
            from LmsCourse c
            join c.modules m
            left join m.subModules sm
            left join sm.codelabs cl
            left join LmsProgress p
            on p.codelab.id = cl.id
            and p.student.id = :studentId
            and p.progress = :status
            
            where c.id = :courseId
            group by sm.id
            """)
    List<GroupedProgressCounts> getSubModuleProgressCounts(
            @Param("courseId") Long courseId,
            @Param("studentId") Long studentId,
            @Param("status") ProgressStatus status);



}
