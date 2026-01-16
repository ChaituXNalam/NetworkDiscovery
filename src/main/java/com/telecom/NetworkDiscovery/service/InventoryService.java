package com.telecom.NetworkDiscovery.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.telecom.NetworkDiscovery.entity.CoreSwitch;
import com.telecom.NetworkDiscovery.entity.FDH;
import com.telecom.NetworkDiscovery.entity.Headend;
import com.telecom.NetworkDiscovery.entity.Splitter;
import com.telecom.NetworkDiscovery.enums.UserRole;
import com.telecom.NetworkDiscovery.repository.CoreSwitchRepository;
import com.telecom.NetworkDiscovery.repository.FDHRepository;
import com.telecom.NetworkDiscovery.repository.HeadendRepository;
import com.telecom.NetworkDiscovery.repository.SplitterRepository;

@Service
public class InventoryService {

	private final HeadendRepository headendRepository;
	private final CoreSwitchRepository switchRepository;
	private final FDHRepository fdhRepository;
	private final SplitterRepository splitterRepository;
	private final AuditLogService auditLogService; // 1. Inject AuditLogService

	public InventoryService(HeadendRepository headendRepository, CoreSwitchRepository switchRepository,
			FDHRepository fdhRepository, SplitterRepository splitterRepository, AuditLogService auditLogService) {
		this.headendRepository = headendRepository;
		this.switchRepository = switchRepository;
		this.fdhRepository = fdhRepository;
		this.splitterRepository = splitterRepository;
		this.auditLogService = auditLogService;
	}

	// --- 1. Headend Operations ---
	public Headend createHeadend(String name, String location) {
		Headend headend = new Headend();
		headend.setName(name);
		headend.setLocation(location);
		Headend saved = headendRepository.save(headend);

		// --- AUDIT LOG ---
		auditLogService.logAction(UserRole.ADMIN, "Network Creation", "Created Headend: " + saved.getName());

		return saved;
	}

	public List<Headend> getAllHeadends() {
		return headendRepository.findAll();
	}

	// --- 2. Switch Operations ---
	@Transactional
	public CoreSwitch addSwitch(Long headendId, String name, String ipAddress) {
		Headend headend = headendRepository.findById(headendId)
				.orElseThrow(() -> new RuntimeException("Headend not found with ID: " + headendId));

		CoreSwitch coreSwitch = new CoreSwitch();
		coreSwitch.setName(name);
		coreSwitch.setIpAddress(ipAddress);
		coreSwitch.setHeadend(headend);

		CoreSwitch saved = switchRepository.save(coreSwitch);

		// --- AUDIT LOG ---
		auditLogService.logAction(UserRole.ADMIN, "Network Creation",
				"Added Core Switch '" + saved.getName() + "' to Headend " + headend.getName());

		return saved;
	}

	// --- 3. FDH Operations ---
	@Transactional
	public FDH addFDH(Long headendId, String name, String location, String region, int maxPorts) {
		Headend headend = headendRepository.findById(headendId)
				.orElseThrow(() -> new RuntimeException("Headend not found with ID: " + headendId));

		FDH fdh = new FDH();
		fdh.setName(name);
		fdh.setLocation(location);
		fdh.setRegion(region);
		fdh.setMaxPorts(maxPorts);
		fdh.setAvailablePorts(maxPorts); // Initialize available ports
		fdh.setHeadend(headend);

		FDH saved = fdhRepository.save(fdh);

		// --- AUDIT LOG ---
		auditLogService.logAction(UserRole.ADMIN, "Network Creation",
				"Added FDH '" + saved.getName() + "' (Region: " + region + ")");

		return saved;
	}

	// --- 4. Splitter Operations ---
	@Transactional
	public Splitter addSplitter(Long fdhId, String model, int portCapacity, String location) {
		// A. Fetch FDH
		FDH fdh = fdhRepository.findById(fdhId)
				.orElseThrow(() -> new RuntimeException("FDH not found with ID: " + fdhId));

		// B. Check FDH Capacity
		if (fdh.getAvailablePorts() <= 0) {
			throw new RuntimeException("Operation Failed: FDH '" + fdh.getName() + "' is fully utilized.");
		}

		// C. Create Splitter
		Splitter splitter = new Splitter();
		splitter.setModel(model);
		splitter.setPortCapacity(portCapacity);
		splitter.setLocation(location);
		splitter.setUsedPorts(0); // Initialize used ports
		splitter.setFdh(fdh);

		// D. Decrease FDH Available Ports
		fdh.setAvailablePorts(fdh.getAvailablePorts() - 1);
		fdhRepository.save(fdh);

		// E. Save Splitter
		Splitter saved = splitterRepository.save(splitter);

		// --- AUDIT LOG ---
		auditLogService.logAction(UserRole.ADMIN, "Network Creation",
				"Added Splitter '" + saved.getModel() + "' to FDH " + fdh.getName());

		return saved;
	}

	/**
	 * Used by CustomerService to assign a customer to a splitter port. Increments
	 * the usedPorts count.
	 */
	@Transactional
	public Splitter allocateSplitterPort(Long splitterId) {
		Splitter splitter = splitterRepository.findById(splitterId)
				.orElseThrow(() -> new RuntimeException("Splitter not found with ID: " + splitterId));

		if (splitter.getUsedPorts() >= splitter.getPortCapacity()) {
			throw new RuntimeException("Operation Failed: Splitter '" + splitter.getModel() + "' is full.");
		}

		splitter.setUsedPorts(splitter.getUsedPorts() + 1);
		return splitterRepository.save(splitter);
		// Note: Logging for this is typically handled by CustomerService ("Network
		// Assignment")
		// but adding a low-level log here is fine if desired.
	}

	/**
	 * Returns only splitters that have space for new customers.
	 */
	public List<Splitter> getAvailableSplitters() {
		return splitterRepository.findAvailableSplitters();
	}

	public List<CoreSwitch> getAllSwitches() {
		return switchRepository.findAll();
	}

	public List<FDH> getAllFDHs() {
		return fdhRepository.findAll();
	}

	public List<Splitter> getAllSplitters() {
		return splitterRepository.findAll();
	}

	@Transactional
	public void releaseSplitterPort(Long splitterId) {
		Splitter splitter = splitterRepository.findById(splitterId)
				.orElseThrow(() -> new RuntimeException("Splitter not found"));

		if (splitter.getUsedPorts() > 0) {
			splitter.setUsedPorts(splitter.getUsedPorts() - 1);
			splitterRepository.save(splitter);

			// --- AUDIT LOG ---
			auditLogService.logAction(UserRole.SYSTEM, "Resource Release",
					"Released port on Splitter " + splitter.getModel() + " (ID: " + splitterId + ")");
		}
	}
}