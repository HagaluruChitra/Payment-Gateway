package com.Payment_Gateway.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Payment_Gateway.entity.AuditLog;
import com.Payment_Gateway.service.AuditLogService;

@RestController
@RequestMapping("/api/auditlogs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    // Create Audit Log
    @PostMapping("/merchant/{merchantId}/payment/{paymentId}")
    public AuditLog createAuditLog(@RequestBody AuditLog auditLog,
                                   @PathVariable Long merchantId,
                                   @PathVariable Long paymentId) {

        return auditLogService.createAuditLog(auditLog, merchantId, paymentId);
    }

    // Get Audit Log by ID
    @GetMapping("/{id}")
    public AuditLog getAuditLogById(@PathVariable Long id) {
        return auditLogService.getAuditLogById(id);
    }

    // Get All Audit Logs
    @GetMapping
    public List<AuditLog> getAllAuditLogs() {
        return auditLogService.getAllAuditLogs();
    }

    // Get Audit Logs by Merchant
    @GetMapping("/merchant/{merchantId}")
    public List<AuditLog> getAuditLogsByMerchant(@PathVariable Long merchantId) {
        return auditLogService.getAuditLogsByMerchant(merchantId);
    }

    // Get Audit Logs by Payment
    @GetMapping("/payment/{paymentId}")
    public List<AuditLog> getAuditLogsByPayment(@PathVariable Long paymentId) {
        return auditLogService.getAuditLogsByPayment(paymentId);
    }
}