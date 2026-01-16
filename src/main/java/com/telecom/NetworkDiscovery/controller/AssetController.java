package com.telecom.NetworkDiscovery.controller;

import com.telecom.NetworkDiscovery.entity.Asset;
import com.telecom.NetworkDiscovery.enums.AssetStatus;
import com.telecom.NetworkDiscovery.repository.AssetRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/assets")
@CrossOrigin(origins = "http://localhost:5173")
public class AssetController {

	private final AssetRepository assetRepository;

	public AssetController(AssetRepository assetRepository) {
		this.assetRepository = assetRepository;
	}

	@GetMapping
	public List<Asset> getAllAssets() {
		return assetRepository.findAll();
	}

	@GetMapping("/available")
	public List<Asset> getAvailableAssets() {
		return assetRepository.findByStatus(AssetStatus.Available);
	}

	@GetMapping("/assigned")
	public List<Asset> getAssignedAssets() {
		return assetRepository.findByStatus(AssetStatus.Assigned);
	}

	@GetMapping("/faulty")
	public List<Asset> getFaultyAssets() {
		return assetRepository.findByStatus(AssetStatus.Faulty);
	}

	@GetMapping("/retired")
	public List<Asset> getRetiredAssets() {
		return assetRepository.findByStatus(AssetStatus.Retired);
	}
}