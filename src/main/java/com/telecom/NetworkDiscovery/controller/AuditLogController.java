package com.telecom.NetworkDiscovery.controller;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.telecom.NetworkDiscovery.entity.AuditLog;
import com.telecom.NetworkDiscovery.enums.UserRole; // Ensure this matches your Enum package
import com.telecom.NetworkDiscovery.service.AuditLogService;

@RestController
@RequestMapping("/api/audit")
@CrossOrigin(origins = "http://localhost:5173")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    /**
     * Get logs with optional filters.
     * Usage: GET /api/audit?role=ADMIN&activity=Login
     */
    @GetMapping
    public List<AuditLog> getLogs(
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) String activity) {
        return auditLogService.getLogs(role, activity);
    }

    /**
     * Export filtered logs to CSV.
     * Usage: GET /api/audit/export?role=TECHNICIAN
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportLogsToCsv(
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) String activity) {
        
        // Fetch filtered logs based on request parameters
        List<AuditLog> logs = auditLogService.getLogs(role, activity);
        
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(out)) {
            // CSV Header
            writer.println("ID,Timestamp,User Role,Activity,Details");
            
            // CSV Data Rows
            for (AuditLog log : logs) {
                writer.printf("%d,%s,%s,%s,%s%n",
                        log.getId(),
                        log.getTimestamp(),
                        log.getPerformedBy(), // Prints Enum name (e.g., "ADMIN")
                        escapeCsv(log.getActivity()),
                        escapeCsv(log.getDetails())
                );
            }
        }

        String filename = "audit_logs_" + System.currentTimeMillis() + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.TEXT_PLAIN)
                .body(out.toByteArray());
    }

    /**
     * Helper to sanitise CSV data.
     * Wraps content in quotes if it contains commas, and escapes existing double quotes.
     */
    private String escapeCsv(String data) {
        if (data == null) return "";
        if (data.contains(",") || data.contains("\"") || data.contains("\n")) {
            return "\"" + data.replace("\"", "\"\"") + "\"";
        }
        return data;
    }
}