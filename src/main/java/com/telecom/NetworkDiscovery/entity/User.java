package com.telecom.NetworkDiscovery.entity;

import com.telecom.NetworkDiscovery.enums.UserRole; 
import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(unique = true, nullable = false)
	private String username;

	@Column(nullable = false)
	private String password;

	@Enumerated(EnumType.STRING) // <--- STORES AS "ADMIN", "PLANNER", etc.
	@Column(nullable = false)
	private UserRole role; // <--- Changed from String to UserRole

	// --- Getters and Setters ---
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public UserRole getRole() {
		return role;
	} // Return type is now UserRole

	public void setRole(UserRole role) {
		this.role = role;
	}
}