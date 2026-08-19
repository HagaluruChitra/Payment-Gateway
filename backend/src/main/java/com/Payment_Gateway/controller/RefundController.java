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

import com.Payment_Gateway.dto.refund.RefundRequest;
import com.Payment_Gateway.dto.refund.RefundResponse;
import com.Payment_Gateway.entity.enums.RefundStatus;
import com.Payment_Gateway.service.RefundService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/refunds")
public class RefundController {

    // =========================================================
    // Dependency
    // =========================================================

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    // =========================================================
    // Create Refund
    // =========================================================

    @PostMapping
    public RefundResponse createRefund(
            @Valid @RequestBody RefundRequest request) {

        return refundService.createRefund(request);
    }

    // =========================================================
    // Get Refund By ID
    // =========================================================

    @GetMapping("/{id}")
    public RefundResponse getRefundById(
            @PathVariable Long id) {

        return refundService.getRefundById(id);
    }

    // =========================================================
    // Get Refund By Reference
    // =========================================================

    @GetMapping("/reference/{refundReference}")
    public RefundResponse getRefundByReference(
            @PathVariable String refundReference) {

        return refundService.getRefundByReference(refundReference);
    }

    // =========================================================
    // Get All Refunds
    // =========================================================

    @GetMapping
    public List<RefundResponse> getAllRefunds() {

        return refundService.getAllRefunds();
    }

    // =========================================================
    // Get Refunds By Payment
    // =========================================================

    @GetMapping("/payment/{paymentId}")
    public List<RefundResponse> getRefundsByPayment(
            @PathVariable Long paymentId) {

        return refundService.getRefundsByPayment(paymentId);
    }

    // =========================================================
    // Get Refunds By Payment & Status
    // =========================================================

    @GetMapping("/payment/{paymentId}/status")
    public List<RefundResponse> getRefundsByPaymentAndStatus(
            @PathVariable Long paymentId,
            @RequestParam RefundStatus status) {

        return refundService.getRefundsByPaymentAndStatus(
                paymentId,
                status);
    }

    // =========================================================
    // Update Refund Status
    // =========================================================

    @PutMapping("/reference/{refundReference}/status")
    public RefundResponse updateRefundStatus(
            @PathVariable String refundReference,
            @RequestParam RefundStatus status) {

        return refundService.updateRefundStatus(
                refundReference,
                status);
    }

    // =========================================================
    // Check Refund Success
    // =========================================================

    @GetMapping("/reference/{refundReference}/success")
    public boolean isRefundSuccessful(
            @PathVariable String refundReference) {

        return refundService.isRefundSuccessful(refundReference);
    }

}