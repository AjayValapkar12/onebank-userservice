package com.user_service.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuditLogs {
	
	private LocalDateTime createdAt = LocalDateTime.now();
	private LocalDateTime updatedAt = LocalDateTime.now();
	private String createdBy;
	private String updatedBy;
	

}
