package com.lms.lms.repository;

import com.lms.lms.domain.LmsUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface LmsUserRepository extends JpaRepository<LmsUser,Long> {

    @Query("select u.id from LmsUser u where u.keycloakId = :keycloakId")
    Optional<Long> findIdByKeycloakId(String keycloakId);

    boolean existsByEmailAndIdNot(String email, Long id);
}
