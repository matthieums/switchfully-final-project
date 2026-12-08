package com.lms.lms.repository;

import com.lms.lms.domain.LmsCodelabComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LmsCodelabCommentRepository extends JpaRepository<LmsCodelabComment, Long> {
    List<LmsCodelabComment> findByCodelabIdAndStudentIdOrderByCreatedAtAsc(Long codelabId, Long studentId);
}

