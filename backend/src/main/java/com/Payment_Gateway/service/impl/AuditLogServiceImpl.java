package com.Payment_Gateway.service.impl;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.stereotype.Service;

import com.Payment_Gateway.entity.AuditLog;
import com.Payment_Gateway.entity.Merchant;
import com.Payment_Gateway.entity.Payment;
import com.Payment_Gateway.repository.AuditLogRepository;
import com.Payment_Gateway.repository.MerchantRepository;
import com.Payment_Gateway.repository.PaymentRepository;
import com.Payment_Gateway.service.AuditLogService;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final MerchantRepository merchantRepository;
    private final PaymentRepository paymentRepository;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository,
                               MerchantRepository merchantRepository,
                               PaymentRepository paymentRepository) {

        this.auditLogRepository = auditLogRepository;
        this.merchantRepository = merchantRepository;
        this.paymentRepository = paymentRepository;
    }

    @Override
    public AuditLog createAuditLog(AuditLog auditLog,
                                   Long merchantId,
                                   Long paymentId) {

        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found"));

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        auditLog.setMerchant(merchant);
        auditLog.setPayment(payment);
        auditLog.setCreatedAt(new Timestamp(System.currentTimeMillis()));

        return auditLogRepository.save(auditLog);
    }

    @Override
    public AuditLog getAuditLogById(Long id) {

        return auditLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit Log not found"));
    }

    @Override
    public List<AuditLog> getAllAuditLogs() {

        return auditLogRepository.findAll();
    }

    @Override
    public List<AuditLog> getAuditLogsByMerchant(Long merchantId) {

        return auditLogRepository.findByMerchant_Id(merchantId);
    }

    @Override
    public List<AuditLog> getAuditLogsByPayment(Long paymentId) {

        return auditLogRepository.findByPayment_Id(paymentId);
    }

}