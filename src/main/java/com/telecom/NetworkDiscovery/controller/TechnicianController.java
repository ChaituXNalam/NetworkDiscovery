package com.telecom.NetworkDiscovery.controller;

import com.telecom.NetworkDiscovery.entity.Customer;
import com.telecom.NetworkDiscovery.enums.ConnectionStatus;
import com.telecom.NetworkDiscovery.repository.CustomerRepository;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/technician")
@CrossOrigin(origins = "http://localhost:5173")
public class TechnicianController {

	private final CustomerRepository customerRepository;

	public TechnicianController(CustomerRepository customerRepository) {
		this.customerRepository = customerRepository;
	}

	// 1. Get "My Tasks" (All Pending Installations)
	@GetMapping("/tasks")
	public List<Customer> getPendingTasks() {
		return customerRepository.findByStatus(ConnectionStatus.PENDING);
	}

	// 2. Complete Installation
	@PostMapping("/complete/{customerId}")
	public Customer completeInstallation(@PathVariable Long customerId, @RequestBody Map<String, Object> techData) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new RuntimeException("Task not found"));

		// Update Technical Details
		if (techData.containsKey("fiberLength")) {
			customer.setFiberLength(Double.valueOf(techData.get("fiberLength").toString()));
		}
		if (techData.containsKey("signalStrength")) {
			customer.setSignalStrength((String) techData.get("signalStrength"));
		}
		if (techData.containsKey("notes")) {
			customer.setInstallationNotes((String) techData.get("notes"));
		}

		customer.setStatus(ConnectionStatus.ACTIVE);
		customer.setInstallationDate(LocalDateTime.now());

		return customerRepository.save(customer);
	}
}