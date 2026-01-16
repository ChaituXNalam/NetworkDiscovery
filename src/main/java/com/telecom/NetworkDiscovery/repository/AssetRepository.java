package com.telecom.NetworkDiscovery.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.telecom.NetworkDiscovery.entity.Asset;
import com.telecom.NetworkDiscovery.enums.AssetStatus;

public interface AssetRepository extends JpaRepository<Asset, Long> {
	
	List<Asset> findByStatus(AssetStatus status);
	Optional<Asset> findBySerialNumber(String serialNumber);

	List<Asset> findByAssignedToCustomerId(Long customerId);
}