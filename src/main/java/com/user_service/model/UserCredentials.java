package com.user_service.model;

import com.user_service.model.enums.MFAType;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "user_credentials")
public class UserCredentials extends AuditLogs{
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String username;
	private String password;
	private Boolean isMFAEnabled;
	private MFAType type; //SMS, EMAIL, OTP
	
	@OneToOne
	@JoinColumn(name = "user_id")
	private User user;

}
