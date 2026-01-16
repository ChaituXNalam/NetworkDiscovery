package com.telecom.NetworkDiscovery.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.telecom.NetworkDiscovery.entity.Asset;
import com.telecom.NetworkDiscovery.entity.Customer;
import com.telecom.NetworkDiscovery.entity.Splitter;
import com.telecom.NetworkDiscovery.enums.AssetStatus;
import com.telecom.NetworkDiscovery.enums.AssetType;
import com.telecom.NetworkDiscovery.enums.UserRole;
import com.telecom.NetworkDiscovery.repository.AssetRepository;
import com.telecom.NetworkDiscovery.repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final InventoryService inventoryService;
    private final AssetRepository assetRepository;
    private final AuditLogService auditLogService; // 1. Inject AuditLogService

    public CustomerService(CustomerRepository customerRepository, InventoryService inventoryService,
            AssetRepository assetRepository, AuditLogService auditLogService) {
        this.customerRepository = customerRepository;
        this.inventoryService = inventoryService;
        this.assetRepository = assetRepository;
        this.auditLogService = auditLogService;
    }

   @Transactional
    public Customer registerCustomer(Customer customer, Long splitterId, String assetSerial, String assetType,
            String assetModel) {
        
	   if (splitterId != null) {
           Splitter assignedSplitter = inventoryService.allocateSplitterPort(splitterId);
           customer.setSplitter(assignedSplitter);
           customer.setAssignedPort(assignedSplitter.getUsedPorts());
           // If splitter assigned immediately, go straight to PENDING (Ready for Tech)
           customer.setStatus(com.telecom.NetworkDiscovery.enums.ConnectionStatus.PENDING);
       } else {
           // NO Splitter -> Status is NEW (Needs Network Planner)
           customer.setStatus(com.telecom.NetworkDiscovery.enums.ConnectionStatus.NEW);
       }

        // 2. Save Customer to generate ID
        Customer savedCustomer = customerRepository.save(customer);

        // --- AUDIT LOG: Customer Registration ---
        auditLogService.logAction(
            UserRole.SUPPORT, // Assuming Support creates the customer
            "Customer Registration", 
            "Registered new customer: " + savedCustomer.getName() + " (ID: " + savedCustomer.getId() + ")"
        );

        // 3. Handle Asset Assignment (if provided)
        if (assetSerial != null && !assetSerial.isEmpty()) {
            Asset asset = assetRepository.findBySerialNumber(assetSerial).orElse(new Asset());

            if (asset.getId() == null) {
                asset.setSerialNumber(assetSerial);
                if (assetType != null && !assetType.isEmpty()) {
                    asset.setAssetType(AssetType.valueOf(assetType));
                } else {
                    asset.setAssetType(AssetType.ONT);
                }
                asset.setModel(assetModel);
            }

            asset.setAssignedToCustomerId(savedCustomer.getId());
            asset.setStatus(AssetStatus.Assigned);
            asset.setAssignedDate(LocalDateTime.now());
            asset.setLocation(savedCustomer.getAddress());

            assetRepository.save(asset);

            // --- AUDIT LOG: Asset Assignment ---
            auditLogService.logAction(
                UserRole.SUPPORT, 
                "Asset Assignment", 
                "Assigned " + asset.getAssetType() + " (SN: " + asset.getSerialNumber() + ") to Customer " + savedCustomer.getName()
            );
        }

        return savedCustomer;
    }
}