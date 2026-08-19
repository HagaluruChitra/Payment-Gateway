package com.Payment_Gateway.service;

import java.util.List;

import com.Payment_Gateway.dto.refund.RefundRequest;
import com.Payment_Gateway.dto.refund.RefundResponse;
import com.Payment_Gateway.entity.enums.RefundStatus;

public interface RefundService {

    // =========================================================
    // Refund Creation
    // =========================================================

    RefundResponse createRefund(
            RefundRequest request);

    // =========================================================
    // Refund Retrieval
    // =========================================================

    RefundResponse getRefundById(
            Long id);

    RefundResponse getRefundByReference(
            String refundReference);

    List<RefundResponse> getAllRefunds();

    List<RefundResponse> getRefundsByPayment(
            Long paymentId);

    List<RefundResponse> getRefundsByPaymentAndStatus(
            Long paymentId,
            RefundStatus status);

    // =========================================================
    // Refund Status
    // =========================================================

    RefundResponse updateRefundStatus(
            String refundReference,
            RefundStatus status);

    // =========================================================
    // Validation
    // =========================================================

    boolean isRefundSuccessful(
            String refundReference);

}