package com.telecom.NetworkDiscovery.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.telecom.NetworkDiscovery.entity.AuditLog;
import com.telecom.NetworkDiscovery.enums.UserRole;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    // Simple method to get logs ordered by newest first
    List<AuditLog> findAllByOrderByTimestampDesc();
    @Query("SELECT a FROM AuditLog a WHERE " +
            "(:role IS NULL OR a.performedBy = :role) AND " +
            "(:activity IS NULL OR a.activity = :activity) " +
            "ORDER BY a.timestamp DESC")
     List<AuditLog> searchLogs(@Param("role") UserRole role, @Param("activity") String activity);
}