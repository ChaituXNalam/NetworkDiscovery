package com.telecom.NetworkDiscovery.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.telecom.NetworkDiscovery.enums.ConnectionStatus;
import com.telecom.NetworkDiscovery.enums.ConnectionType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "customer_id")
	private Long id;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(columnDefinition = "TEXT")
	private String address;

	@Column(length = 100)
	private String neighborhood;

	@Column(length = 50)
	private String plan;

	@Column(name = "fiber_length")
	private Double fiberLength;

	@Column(name = "signal_strength")
	private String signalStrength;

	@Column(name = "installation_notes")
	private String installationNotes;

	@Column(name = "installation_date")
	private LocalDateTime installationDate;

	// --- UPDATED: Use Enum ---
	@Enumerated(EnumType.STRING)
	@Column(name = "connection_type")
	private ConnectionType connectionType;

	// --- UPDATED: Use Enum ---
	@Enumerated(EnumType.STRING)
	@Column(name = "status")
	private ConnectionStatus status;

	@ManyToOne
	@JoinColumn(name = "splitter_id")
	@JsonIgnore
	private Splitter splitter;

	@Column(name = "assigned_port")
	private Integer assignedPort;

	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;

	// --- Constructors ---
	public Customer() {
	}

	@PrePersist
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
	}

	// --- Getters and Setters ---

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getNeighborhood() {
		return neighborhood;
	}

	public void setNeighborhood(String neighborhood) {
		this.neighborhood = neighborhood;
	}

	public String getPlan() {
		return plan;
	}

	public void setPlan(String plan) {
		this.plan = plan;
	}

	// --- UPDATED GETTER/SETTER FOR ENUMS ---

	public ConnectionType getConnectionType() {
		return connectionType;
	}

	public void setConnectionType(ConnectionType connectionType) {
		this.connectionType = connectionType;
	}

	public ConnectionStatus getStatus() {
		return status;
	}

	public void setStatus(ConnectionStatus status) {
		this.status = status;
	}

	// ---------------------------------------

	public Splitter getSplitter() {
		return splitter;
	}

	public void setSplitter(Splitter splitter) {
		this.splitter = splitter;
	}

	public Integer getAssignedPort() {
		return assignedPort;
	}

	public void setAssignedPort(Integer assignedPort) {
		this.assignedPort = assignedPort;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public Double getFiberLength() {
		return fiberLength;
	}

	public void setFiberLength(Double fiberLength) {
		this.fiberLength = fiberLength;
	}

	public String getSignalStrength() {
		return signalStrength;
	}

	public void setSignalStrength(String signalStrength) {
		this.signalStrength = signalStrength;
	}

	public String getInstallationNotes() {
		return installationNotes;
	}

	public void setInstallationNotes(String installationNotes) {
		this.installationNotes = installationNotes;
	}

	public LocalDateTime getInstallationDate() {
		return installationDate;
	}

	public void setInstallationDate(LocalDateTime installationDate) {
		this.installationDate = installationDate;
	}
}