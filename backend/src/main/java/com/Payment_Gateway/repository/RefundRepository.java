package com.Payment_Gateway.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.Payment_Gateway.entity.Refund;
import com.Payment_Gateway.entity.enums.RefundStatus;

@Repository
public interface RefundRepository extends JpaRepository<Refund, Long> {

    // =========================================================
    // Find Refund
    // =========================================================

    Optional<Refund> findByRefundReference(
            String refundReference);

    boolean existsByRefundReference(
            String refundReference);

    // =========================================================
    // Payment Refunds
    // =========================================================

    List<Refund> findByPayment_Id(
            Long paymentId);

    List<Refund> findByPayment_IdAndStatus(
            Long paymentId,
            RefundStatus status);

    // =========================================================
    // Refund Status
    // =========================================================

    List<Refund> findByStatus(
            RefundStatus status);

    // =========================================================
    // Refund Amount
    // =========================================================

    List<Refund> findByPayment_IdOrderByCreatedAtAsc(
            Long paymentId);

}