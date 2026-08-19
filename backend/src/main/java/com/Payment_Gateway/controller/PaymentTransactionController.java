package com.Payment_Gateway.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.Payment_Gateway.dto.PaymentTransaction.PaymentTransactionRequest;
import com.Payment_Gateway.dto.PaymentTransaction.PaymentTransactionResponse;
import com.Payment_Gateway.entity.enums.TransactionStatus;
import com.Payment_Gateway.service.PaymentTransactionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transactions")
public class PaymentTransactionController {

    // =========================================================
    // Dependency
    // =========================================================

    private final PaymentTransactionService paymentTransactionService;

    public PaymentTransactionController(
            PaymentTransactionService paymentTransactionService) {

        this.paymentTransactionService = paymentTransactionService;
    }

    // =========================================================
    // Create Transaction
    // =========================================================

    @PostMapping
    public PaymentTransactionResponse createTransaction(
            @Valid @RequestBody PaymentTransactionRequest request) {

        return paymentTransactionService.createTransaction(request);
    }

    // =========================================================
    // Get Transaction By Database ID
    // =========================================================

    @GetMapping("/{id}")
    public PaymentTransactionResponse getTransactionById(
            @PathVariable Long id) {

        return paymentTransactionService.getTransactionById(id);
    }

    // =========================================================
    // Get Transaction By Gateway Transaction ID
    // =========================================================

    @GetMapping("/reference/{transactionReference}")
    public PaymentTransactionResponse getTransactionByReference(
            @PathVariable String transactionReference) {

        return paymentTransactionService
                .getTransactionByReference(transactionReference);
    }

    // =========================================================
    // Get All Transactions
    // =========================================================

    @GetMapping
    public List<PaymentTransactionResponse> getAllTransactions() {

        return paymentTransactionService.getAllTransactions();
    }

    // =========================================================
    // Get Transactions By Payment
    // =========================================================

    @GetMapping("/payment/{paymentId}")
    public List<PaymentTransactionResponse> getTransactionsByPayment(
            @PathVariable Long paymentId) {

        return paymentTransactionService
                .getTransactionsByPayment(paymentId);
    }

    // =========================================================
    // Get Transactions By Payment & Status
    // =========================================================

    @GetMapping("/payment/{paymentId}/status")
    public List<PaymentTransactionResponse> getTransactionsByPaymentAndStatus(
            @PathVariable Long paymentId,
            @RequestParam TransactionStatus status) {

        return paymentTransactionService
                .getTransactionsByPaymentAndStatus(
                        paymentId,
                        status);
    }

    // =========================================================
    // Update Transaction Status
    // =========================================================

    @PutMapping("/reference/{transactionReference}/status")
    public PaymentTransactionResponse updateTransactionStatus(
            @PathVariable String transactionReference,
            @RequestParam TransactionStatus status,
            @RequestParam String gatewayResponse) {

        return paymentTransactionService
                .updateTransactionStatus(
                        transactionReference,
                        status,
                        gatewayResponse);
    }

    // =========================================================
    // Check Transaction Success
    // =========================================================

    @GetMapping("/reference/{transactionReference}/success")
    public boolean isTransactionSuccessful(
            @PathVariable String transactionReference) {

        return paymentTransactionService
                .isTransactionSuccessful(transactionReference);
    }
}