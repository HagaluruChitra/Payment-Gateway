package com.Payment_Gateway.service;

import java.util.List;

import com.Payment_Gateway.entity.AuditLog;

public interface AuditLogService {

    AuditLog createAuditLog(AuditLog auditLog,
                            Long merchantId,
                            Long paymentId);

    AuditLog getAuditLogById(Long id);

    List<AuditLog> getAllAuditLogs();

    List<AuditLog> getAuditLogsByMerchant(Long merchantId);

    List<AuditLog> getAuditLogsByPayment(Long paymentId);

}