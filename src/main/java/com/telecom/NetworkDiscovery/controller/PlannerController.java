package com.telecom.NetworkDiscovery.controller;

import com.telecom.NetworkDiscovery.entity.Asset;
import com.telecom.NetworkDiscovery.entity.Customer;
import com.telecom.NetworkDiscovery.entity.Splitter;
import com.telecom.NetworkDiscovery.enums.AssetStatus;
import com.telecom.NetworkDiscovery.enums.AssetType;
import com.telecom.NetworkDiscovery.enums.ConnectionStatus;
import com.telecom.NetworkDiscovery.repository.AssetRepository;
import com.telecom.NetworkDiscovery.repository.CustomerRepository;
import com.telecom.NetworkDiscovery.repository.SplitterRepository;
import com.telecom.NetworkDiscovery.service.InventoryService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/planner")
@CrossOrigin(origins = "http://localhost:5173")
public class PlannerController {

	private final CustomerRepository customerRepository;
	private final SplitterRepository splitterRepository;
	private final InventoryService inventoryService;
	private final AssetRepository assetRepository;

	public PlannerController(CustomerRepository customerRepository, SplitterRepository splitterRepository,
			InventoryService inventoryService, AssetRepository assetRepository) {
		this.customerRepository = customerRepository;
		this.splitterRepository = splitterRepository;
		this.inventoryService = inventoryService;
		this.assetRepository = assetRepository;
	}

	// 1. Get Unassigned Customers (Status = NEW)
	@GetMapping("/new-requests")
	public List<Customer> getNewRequests() {
		return customerRepository.findByStatus(ConnectionStatus.NEW);
	}

	// 2. Recommend Splitters based on Customer Neighborhood -> FDH Region
	@GetMapping("/recommend/{customerId}")
	public List<Splitter> recommendSplitters(@PathVariable Long customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new RuntimeException("Customer not found"));

		String region = customer.getNeighborhood();
		if (region == null || region.isEmpty())
			return List.of();

		return splitterRepository.findAvailableByRegion(region);
	}

	// 3. Assign Network (Splitter + Assets)
	@PostMapping("/assign/{customerId}")
	public Customer assignNetwork(@PathVariable Long customerId, @RequestParam Long splitterId,
			@RequestParam(required = false) String assetSerial, @RequestParam(required = false) String assetType) {

		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new RuntimeException("Customer not found"));

		// Allocate Splitter
		Splitter splitter = inventoryService.allocateSplitterPort(splitterId);
		customer.setSplitter(splitter);
		customer.setAssignedPort(splitter.getUsedPorts());

		// Update Status to PENDING (Ready for Technician)
		customer.setStatus(ConnectionStatus.PENDING);
		Customer saved = customerRepository.save(customer);

		// Assign Asset if provided
		if (assetSerial != null && !assetSerial.isEmpty()) {
			Asset asset = assetRepository.findBySerialNumber(assetSerial).orElse(new Asset());
			if (asset.getId() == null) {
				asset.setSerialNumber(assetSerial);
				asset.setAssetType(AssetType.valueOf(assetType));
				asset.setModel("Planner Assigned");
			}
			asset.setAssignedToCustomerId(saved.getId());
			asset.setStatus(AssetStatus.Assigned);
			asset.setAssignedDate(LocalDateTime.now());
			asset.setLocation(saved.getAddress());
			assetRepository.save(asset);
		}

		return saved;
	}
}