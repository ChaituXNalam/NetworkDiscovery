package com.telecom.NetworkDiscovery.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "CoreSwitch")
public class CoreSwitch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "switch_id")
    private Long id;

    @Column(length = 100)
    private String name;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @ManyToOne
    @JoinColumn(name = "headend_id")
    @JsonIgnore // Prevents infinite recursion
    private Headend headend;

    public CoreSwitch() {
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

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Headend getHeadend() {
        return headend;
    }

    public void setHeadend(Headend headend) {
        this.headend = headend;
    }
    
    // --- Virtual Properties for JSON ---

    @JsonProperty("headendId") 
    public Long getHeadendId() {
        return headend != null ? headend.getId() : null;
    }

    // NEW: Exposes the Headend Name for the frontend table
    @JsonProperty("headendName")
    public String getHeadendName() {
        return headend != null ? headend.getName() : "Unassigned";
    }
}