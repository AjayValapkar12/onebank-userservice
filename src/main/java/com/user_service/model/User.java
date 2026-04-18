package com.user_service.model;


import jakarta.persistence.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@Entity
@Table(name = "users")
@Data
@RequiredArgsConstructor
public class User extends AuditLogs{
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String username;
	private String mobile;
	private String email;
	private Boolean isUserLocked;

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		User user = (User) o;
		return Objects.equals(id, user.id) && Objects.equals(username, user.username) && Objects.equals(mobile, user.mobile) && Objects.equals(email, user.email) ;
	}

	@Override public int hashCode() {
		return Objects.hash(id, username, mobile, email);
	}
}
