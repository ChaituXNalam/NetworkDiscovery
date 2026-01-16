package com.telecom.NetworkDiscovery.entity;

import java.time.LocalDateTime;

import com.telecom.NetworkDiscovery.enums.UserRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private LocalDateTime timestamp;

	@Enumerated(EnumType.STRING) // Saves as "ADMIN", "PLANNER", etc. in DB
	private UserRole performedBy;

	private String activity;

	@Column(length = 1000)
	private String details;

	public AuditLog() {
	}

	public AuditLog(UserRole performedBy, String activity, String details) {
		this.timestamp = LocalDateTime.now();
		this.performedBy = performedBy;
		this.activity = activity;
		this.details = details;
	}

	// Getters and Setters
	public Long getId() {
		return id;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public UserRole getPerformedBy() {
		return performedBy;
	}

	public String getActivity() {
		return activity;
	}

	public String getDetails() {
		return details;
	}
}