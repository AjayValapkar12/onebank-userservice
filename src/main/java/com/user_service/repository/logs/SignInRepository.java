package com.user_service.repository.logs;

import com.user_service.model.logs.SignInLogs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SignInRepository extends JpaRepository<SignInLogs, String> {
}
