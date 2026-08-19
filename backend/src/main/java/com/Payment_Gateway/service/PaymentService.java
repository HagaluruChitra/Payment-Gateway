package com.Payment_Gateway.service;

import java.util.List;

import com.Payment_Gateway.dto.payment.PaymentRequest;
import com.Payment_Gateway.dto.payment.PaymentResponse;
import com.Payment_Gateway.entity.enums.PaymentStatus;

public interface PaymentService {

    // =========================================================
    // Payment Creation
    // =========================================================

    PaymentResponse createPayment(
            String secretKey,
            String idempotencyKey,
            PaymentRequest request);

    // =========================================================
    // Payment Retrieval
    // =========================================================

    PaymentResponse getPaymentById(
            Long id);

    PaymentResponse getPaymentByPaymentReference(
            String paymentReference);

    PaymentResponse getPaymentByOrderId(
            String orderId);

    List<PaymentResponse> getAllPayments();

    List<PaymentResponse> getPaymentsByMerchant(
            Long merchantId);

    List<PaymentResponse> getPaymentsByMerchantAndStatus(
            Long merchantId,
            PaymentStatus status);

    // =========================================================
    // Payment Status Operations
    // =========================================================

    PaymentResponse updatePaymentStatus(
            String paymentReference,
            PaymentStatus status);

    PaymentResponse cancelPayment(
            String paymentReference);

    // =========================================================
    // Validation
    // =========================================================

    boolean isPaymentSuccessful(
            String paymentReference);

}