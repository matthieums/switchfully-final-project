package com.lms.lms.repository;

import com.lms.lms.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {

    @Query("select u.id from User u where u.keycloakId = :keycloakId")
    Optional<Long> findIdByKeycloakId(String keycloakId);
}
