package com.Payment_Gateway.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.Payment_Gateway.entity.PaymentTransaction;
import com.Payment_Gateway.entity.enums.TransactionStatus;

@Repository
public interface PaymentTransactionRepository
        extends JpaRepository<PaymentTransaction, Long> {

    // =========================================================
    // Find Transaction
    // =========================================================

    Optional<PaymentTransaction> findByGatewayTransactionId(
            String gatewayTransactionId);

    // =========================================================
    // Payment Transactions
    // =========================================================

    List<PaymentTransaction> findByPayment_Id(Long paymentId);

    List<PaymentTransaction> findByPayment_IdAndStatus(
            Long paymentId,
            TransactionStatus status);

    // =========================================================
    // Status
    // =========================================================

    List<PaymentTransaction> findByStatus(
            TransactionStatus status);

    // =========================================================
    // Validation
    // =========================================================

    boolean existsByGatewayTransactionId(
            String gatewayTransactionId);

}