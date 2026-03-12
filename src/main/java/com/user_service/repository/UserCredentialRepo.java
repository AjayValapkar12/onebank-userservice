package com.user_service.repository;

import com.user_service.model.UserCredentials;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserCredentialRepo extends JpaRepository<UserCredentials, Long> {
    Optional<UserCredentials> findByUserId(Long userId);
}
