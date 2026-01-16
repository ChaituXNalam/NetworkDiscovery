package com.telecom.NetworkDiscovery.controller;

import com.telecom.NetworkDiscovery.entity.Asset;
import com.telecom.NetworkDiscovery.entity.Customer;
import com.telecom.NetworkDiscovery.enums.AssetStatus;
import com.telecom.NetworkDiscovery.enums.ConnectionStatus;
import com.telecom.NetworkDiscovery.repository.AssetRepository;
import com.telecom.NetworkDiscovery.repository.CustomerRepository;
import com.telecom.NetworkDiscovery.service.InventoryService;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/support")
@CrossOrigin(origins = "http://localhost:5173")
public class SupportController {

    private final CustomerRepository customerRepository;
    private final AssetRepository assetRepository;
    private final InventoryService inventoryService;

    public SupportController(CustomerRepository customerRepository, 
                             AssetRepository assetRepository,
                             InventoryService inventoryService) {
        this.customerRepository = customerRepository;
        this.assetRepository = assetRepository;
        this.inventoryService = inventoryService;
    }

    // 1. Search Customer by Name or ID
    @GetMapping("/search")
    public List<Customer> searchCustomers(@RequestParam String query) {
        // Simple search by name matching
        // In real app, add findByNameContainingIgnoreCase in Repository
        return customerRepository.findAll().stream()
                .filter(c -> c.getName().toLowerCase().contains(query.toLowerCase()) 
                          || String.valueOf(c.getId()).equals(query))
                .toList();
    }

    // 2. Deactivate Customer
    @PostMapping("/deactivate/{customerId}")
    @Transactional
    public Customer deactivateCustomer(@PathVariable Long customerId, @RequestBody Map<String, String> payload) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // A. Release Network Resources (Splitter)
        if (customer.getSplitter() != null) {
            inventoryService.releaseSplitterPort(customer.getSplitter().getId());
            customer.setSplitter(null);
            customer.setAssignedPort(null);
        }

        // B. Reclaim Assets (Unassign them)
        List<Asset> assets = assetRepository.findByAssignedToCustomerId(customerId);
        for (Asset asset : assets) {
            asset.setAssignedToCustomerId(null);
            asset.setStatus(AssetStatus.Available); // Make available for next customer
            asset.setLocation("Warehouse (Returned)");
            assetRepository.save(asset);
        }

        // C. Update Customer Status
        customer.setStatus(ConnectionStatus.INACTIVE);
        
        // Save Exit Reason/Notes (Assuming you added these fields to Customer entity, 
        // if not, we just save the status change for now)
        // customer.setExitReason(payload.get("reason"));
        
        return customerRepository.save(customer);
    }
}