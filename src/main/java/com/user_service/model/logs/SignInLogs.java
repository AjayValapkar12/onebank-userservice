package com.user_service.model.logs;

import com.user_service.model.User;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
@Table
@Entity
@Data
public class SignInLogs {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    private LocalDateTime signInDate;
    private Long noOfAttempts;
    private String idAddress;
    private String deviceType;
    private LocalDateTime createdAt=LocalDateTime.now();


}
