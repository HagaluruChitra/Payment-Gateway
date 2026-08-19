package com.Payment_Gateway.service;

import java.util.List;

import com.Payment_Gateway.dto.PaymentTransaction.PaymentTransactionRequest;
import com.Payment_Gateway.dto.PaymentTransaction.PaymentTransactionResponse;
import com.Payment_Gateway.entity.enums.TransactionStatus;

public interface PaymentTransactionService {

    // =========================================================
    // Transaction Creation
    // =========================================================

    PaymentTransactionResponse createTransaction(
            PaymentTransactionRequest request);

    // =========================================================
    // Transaction Retrieval
    // =========================================================

    PaymentTransactionResponse getTransactionById(Long id);

    PaymentTransactionResponse getTransactionByReference(
            String transactionReference);

    List<PaymentTransactionResponse> getAllTransactions();

    List<PaymentTransactionResponse> getTransactionsByPayment(
            Long paymentId);

    List<PaymentTransactionResponse> getTransactionsByPaymentAndStatus(
            Long paymentId,
            TransactionStatus status);

    // =========================================================
    // Transaction Status
    // =========================================================

    PaymentTransactionResponse updateTransactionStatus(
            String transactionReference,
            TransactionStatus status,
            String gatewayResponse);

    // =========================================================
    // Validation
    // =========================================================

    boolean isTransactionSuccessful(
            String transactionReference);

}