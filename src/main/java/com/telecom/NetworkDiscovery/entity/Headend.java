package com.telecom.NetworkDiscovery.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Headend")
public class Headend {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "headend_id")
    private Long id;

    @Column(length = 100)
    private String name;

    @Column(length = 100)
    private String location;

    // 1. Existing relationship to CoreSwitch
    @OneToMany(mappedBy = "headend", cascade = CascadeType.ALL)
    @JsonIgnore // Prevents infinite recursion
    private List<CoreSwitch> switches = new ArrayList<>();

    // 2. NEW: Relationship to FDH (Matches your SQL Schema)
    @OneToMany(mappedBy = "headend", cascade = CascadeType.ALL)
    @JsonIgnore 
    private List<FDH> fdhs = new ArrayList<>();

    public Headend() {
    }

    // --- Getters & Setters ---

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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<CoreSwitch> getSwitches() {
        return switches;
    }

    public void setSwitches(List<CoreSwitch> switches) {
        this.switches = switches;
    }

    public List<FDH> getFdhs() {
        return fdhs;
    }

    public void setFdhs(List<FDH> fdhs) {
        this.fdhs = fdhs;
    }
}