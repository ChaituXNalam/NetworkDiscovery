package com.telecom.NetworkDiscovery.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.telecom.NetworkDiscovery.entity.Customer;
import com.telecom.NetworkDiscovery.enums.ConnectionStatus;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

	List<Customer> findByStatus(ConnectionStatus status);
}