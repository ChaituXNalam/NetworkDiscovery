package com.telecom.NetworkDiscovery.controller;

import com.telecom.NetworkDiscovery.entity.CoreSwitch;
import com.telecom.NetworkDiscovery.entity.FDH;
import com.telecom.NetworkDiscovery.entity.Headend;
import com.telecom.NetworkDiscovery.entity.Splitter;
import com.telecom.NetworkDiscovery.service.InventoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

	private final InventoryService inventoryService;

	public InventoryController(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	// --- Headend Endpoints ---
	@PostMapping("/headend")
	public Headend createHeadend(@RequestParam String name, @RequestParam String location) {
		return inventoryService.createHeadend(name, location);
	}

	@GetMapping("/headend")
	public List<Headend> getAllHeadends() {
		return inventoryService.getAllHeadends();
	}

	// --- Switch Endpoints ---
	@PostMapping("/switch")
	public CoreSwitch addSwitch(@RequestParam Long headendId, @RequestParam String name,
			@RequestParam String ipAddress) {
		return inventoryService.addSwitch(headendId, name, ipAddress);
	}

	// --- FDH Endpoints ---
	@PostMapping("/fdh")
	public FDH addFDH(@RequestParam Long headendId, @RequestParam String name, @RequestParam String location,
			@RequestParam String region, @RequestParam(defaultValue = "48") int maxPorts) {
		return inventoryService.addFDH(headendId, name, location, region, maxPorts);
	}

	// --- Splitter Endpoints ---
	@PostMapping("/splitter")
	public Splitter addSplitter(@RequestParam Long fdhId, @RequestParam String model, @RequestParam int portCapacity,
			@RequestParam String location) {
		return inventoryService.addSplitter(fdhId, model, portCapacity, location);
	}

	// Use this for the dropdown in "Customer Registration"
	@GetMapping("/splitters/available")
	public List<Splitter> getAvailableSplitters() {
		return inventoryService.getAvailableSplitters();
	}

	@GetMapping("/switch")
	public List<CoreSwitch> getAllSwitches() {
		return inventoryService.getAllSwitches();
	}

	@GetMapping("/fdh")
	public List<FDH> getAllFDHs() {
		return inventoryService.getAllFDHs();
	}

	@GetMapping("/splitter")
	public List<Splitter> getAllSplitters() {
		return inventoryService.getAllSplitters();
	}
}