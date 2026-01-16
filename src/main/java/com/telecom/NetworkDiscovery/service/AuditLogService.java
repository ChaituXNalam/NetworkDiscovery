package com.telecom.NetworkDiscovery.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.telecom.NetworkDiscovery.entity.AuditLog;
import com.telecom.NetworkDiscovery.enums.UserRole;
import com.telecom.NetworkDiscovery.repository.AuditLogRepository;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Retrieves logs with optional filtering.
     * If role or activity is null, the repository query ignores them.
     */
    public List<AuditLog> getLogs(UserRole role, String activity) {
        return auditLogRepository.searchLogs(role, activity);
    }

    public void logAction(UserRole user, String activity, String details) {
        AuditLog log = new AuditLog(user, activity, details);
        auditLogRepository.save(log);
    }

    // Kept for backward compatibility, though getLogs(null, null) achieves the same result
    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAllByOrderByTimestampDesc();
    }
}