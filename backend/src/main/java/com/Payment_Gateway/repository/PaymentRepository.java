package com.Payment_Gateway.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.Payment_Gateway.entity.Payment;
import com.Payment_Gateway.entity.enums.PaymentStatus;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // =========================================================
    // Find Payment
    // =========================================================

    Optional<Payment> findById(Long id);

    Optional<Payment> findByPaymentReference(
            String paymentReference);

    Optional<Payment> findByOrderId(
            String orderId);

    Optional<Payment> findByIdempotencyKey(
            String idempotencyKey);

    // =========================================================
    // Merchant Payments
    // =========================================================

    List<Payment> findByMerchant_Id(
            Long merchantId);

    List<Payment> findByMerchant_IdAndStatus(
            Long merchantId,
            PaymentStatus status);

    // =========================================================
    // Payment Status
    // =========================================================

    List<Payment> findByStatus(
            PaymentStatus status);

    // =========================================================
    // Business Rule Validation
    // =========================================================

    boolean existsByPaymentReference(
            String paymentReference);

    boolean existsByOrderId(
            String orderId);

    boolean existsByIdempotencyKey(
            String idempotencyKey);
}