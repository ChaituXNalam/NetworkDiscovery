package com.telecom.NetworkDiscovery.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Splitter")
public class Splitter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "splitter_id")
    private Long id;

    @Column(length = 50)
    private String model;

    @Column(name = "port_capacity")
    private Integer portCapacity;

    @Column(name = "used_ports")
    private Integer usedPorts;

    @Column(length = 100)
    private String location;

    @ManyToOne
    @JoinColumn(name = "fdh_id")
    private FDH fdh;

    @OneToMany(mappedBy = "splitter", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Customer> customers = new ArrayList<>();

    public Splitter() {
    }

    @PrePersist
    public void init() {
        if (this.usedPorts == null) {
            this.usedPorts = 0;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getPortCapacity() {
        return portCapacity;
    }

    public void setPortCapacity(Integer portCapacity) {
        this.portCapacity = portCapacity;
    }

    public Integer getUsedPorts() {
        return usedPorts;
    }

    public void setUsedPorts(Integer usedPorts) {
        this.usedPorts = usedPorts;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public FDH getFdh() {
        return fdh;
    }

    public void setFdh(FDH fdh) {
        this.fdh = fdh;
    }

    public List<Customer> getCustomers() {
        return customers;
    }

    public void setCustomers(List<Customer> customers) {
        this.customers = customers;
    }
}