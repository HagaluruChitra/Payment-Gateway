package com.Payment_Gateway.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.Payment_Gateway.entity.AuditLog;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByMerchant_Id(Long merchantId);

    List<AuditLog> findByPayment_Id(Long paymentId);

}