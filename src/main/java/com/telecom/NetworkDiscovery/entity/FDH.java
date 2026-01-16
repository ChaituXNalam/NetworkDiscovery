package com.telecom.NetworkDiscovery.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "FDH")
public class FDH {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fdh_id")
    private Long id;

    @Column(length = 100)
    private String name;

    @Column(length = 100)
    private String location;

    @Column(length = 100)
    private String region;

    @Column(name = "max_ports")
    private Integer maxPorts; 

    @Column(name = "available_ports")
    private Integer availablePorts; 

    @ManyToOne
    @JoinColumn(name = "headend_id")
    private Headend headend;

    @OneToMany(mappedBy = "fdh", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Splitter> splitters = new ArrayList<>();

   
    public FDH() {
    }

   
    @PrePersist
    public void ensureAvailability() {
        if (this.availablePorts == null && this.maxPorts != null) {
            this.availablePorts = this.maxPorts;
        }
    }

    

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

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public Integer getMaxPorts() {
        return maxPorts;
    }

    public void setMaxPorts(Integer maxPorts) {
        this.maxPorts = maxPorts;
      
        if (this.availablePorts == null) {
            this.availablePorts = maxPorts;
        }
    }

    public Integer getAvailablePorts() {
        return availablePorts;
    }

    public void setAvailablePorts(Integer availablePorts) {
        this.availablePorts = availablePorts;
    }

    public Headend getHeadend() {
        return headend;
    }

    public void setHeadend(Headend headend) {
        this.headend = headend;
    }

    public List<Splitter> getSplitters() {
        return splitters;
    }

    public void setSplitters(List<Splitter> splitters) {
        this.splitters = splitters;
    }
}