package com.telecom.NetworkDiscovery.controller;

import com.telecom.NetworkDiscovery.entity.Customer;
import com.telecom.NetworkDiscovery.service.CustomerService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

	private final CustomerService customerService;

	public CustomerController(CustomerService customerService) {
		this.customerService = customerService;
	}

	@PostMapping
	public Customer createCustomer(@RequestBody Customer customer, @RequestParam(required = false) Long splitterId,
			@RequestParam(required = false) String assetSerial, @RequestParam(required = false) String assetType,
			@RequestParam(required = false) String assetModel) {

		return customerService.registerCustomer(customer, splitterId, assetSerial, assetType, assetModel);
	}
}