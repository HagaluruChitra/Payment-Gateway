package com.Payment_Gateway.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.Payment_Gateway.dto.payment.PaymentRequest;
import com.Payment_Gateway.dto.payment.PaymentResponse;
import com.Payment_Gateway.entity.enums.PaymentStatus;
import com.Payment_Gateway.service.PaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    // =========================================================
    // Dependency
    // =========================================================

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // =========================================================
    // Create Payment
    // =========================================================

    @PostMapping
    public PaymentResponse createPayment(

            @RequestHeader("X-API-KEY") String secretKey,

            @RequestHeader("Idempotency-Key") String idempotencyKey,

            @Valid @RequestBody PaymentRequest request) {

        return paymentService.createPayment(
                secretKey,
                idempotencyKey,
                request);
    }

    // =========================================================
    // Payment Retrieval
    // =========================================================

    @GetMapping("/id/{id}")
    public PaymentResponse getPaymentById(
            @PathVariable Long id) {

        return paymentService.getPaymentById(id);
    }

    @GetMapping("/reference/{paymentReference}")
    public PaymentResponse getPaymentByPaymentReference(
            @PathVariable String paymentReference) {

        return paymentService.getPaymentByPaymentReference(
                paymentReference);
    }

    @GetMapping("/reference/{paymentReference}/success")
    public boolean isPaymentSuccessful(
            @PathVariable String paymentReference) {

        return paymentService.isPaymentSuccessful(
                paymentReference);
    }

    @GetMapping("/order/{orderId}")
    public PaymentResponse getPaymentByOrderId(
            @PathVariable String orderId) {

        return paymentService.getPaymentByOrderId(orderId);
    }

    @GetMapping
    public List<PaymentResponse> getAllPayments() {

        return paymentService.getAllPayments();
    }

    @GetMapping("/merchant/{merchantId}")
    public List<PaymentResponse> getPaymentsByMerchant(
            @PathVariable Long merchantId) {

        return paymentService.getPaymentsByMerchant(merchantId);
    }

    @GetMapping("/merchant/{merchantId}/status")
    public List<PaymentResponse> getPaymentsByMerchantAndStatus(
            @PathVariable Long merchantId,
            @RequestParam PaymentStatus status) {

        return paymentService.getPaymentsByMerchantAndStatus(
                merchantId,
                status);
    }

    // =========================================================
    // Payment Status Operations
    // =========================================================

    @PutMapping("/reference/{paymentReference}/status")
    public PaymentResponse updatePaymentStatus(
            @PathVariable String paymentReference,
            @RequestParam PaymentStatus status) {

        return paymentService.updatePaymentStatus(
                paymentReference,
                status);
    }

    @PutMapping("/reference/{paymentReference}/cancel")
    public PaymentResponse cancelPayment(
            @PathVariable String paymentReference) {

        return paymentService.cancelPayment(
                paymentReference);
    }

}