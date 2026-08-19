package com.Payment_Gateway.service.impl;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Payment_Gateway.dto.refund.RefundRequest;
import com.Payment_Gateway.dto.refund.RefundResponse;
import com.Payment_Gateway.entity.Payment;
import com.Payment_Gateway.entity.Refund;
import com.Payment_Gateway.entity.enums.PaymentStatus;
import com.Payment_Gateway.entity.enums.RefundStatus;
import com.Payment_Gateway.exception.InvalidRefundAmountException;
import com.Payment_Gateway.exception.InvalidRefundStatusException;
import com.Payment_Gateway.exception.PaymentNotFoundException;
import com.Payment_Gateway.exception.PaymentNotRefundableException;
import com.Payment_Gateway.exception.RefundLimitExceededException;
import com.Payment_Gateway.exception.RefundNotFoundException;
import com.Payment_Gateway.repository.PaymentRepository;
import com.Payment_Gateway.repository.RefundRepository;
import com.Payment_Gateway.service.RefundService;

@Service
@Transactional
public class RefundServiceImpl implements RefundService {

    // =========================================================
    // Dependencies
    // =========================================================

    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;

    // =========================================================
    // Constructor
    // =========================================================

    public RefundServiceImpl(
            RefundRepository refundRepository,
            PaymentRepository paymentRepository) {

        this.refundRepository = refundRepository;
        this.paymentRepository = paymentRepository;
    }

    // =========================================================
    // Helper Methods
    // =========================================================

    private Payment findPaymentByReferenceOrThrow(
            String paymentReference) {

        return paymentRepository
                .findByPaymentReference(paymentReference)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found : "
                                        + paymentReference));
    }

    private Refund findRefundByIdOrThrow(
            Long id) {

        return refundRepository.findById(id)
                .orElseThrow(() ->
                        new RefundNotFoundException(
                                "Refund not found with id : "
                                        + id));
    }

    private Refund findRefundByReferenceOrThrow(
            String refundReference) {

        return refundRepository
                .findByRefundReference(refundReference)
                .orElseThrow(() ->
                        new RefundNotFoundException(
                                "Refund not found : "
                                        + refundReference));
    }

    // =========================================================
    // Validation Methods
    // =========================================================

    private void validateRefundAmount(
            BigDecimal refundAmount) {

        if (refundAmount == null ||
                refundAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new InvalidRefundAmountException(
                    "Refund amount must be greater than zero.");
        }
    }

    private void validatePaymentForRefund(
            Payment payment) {

        if (payment.getStatus() != PaymentStatus.SUCCESS) {

            throw new PaymentNotRefundableException(
                    "Only SUCCESS payments can be refunded.");
        }
    }

    private void validateRefundStatus(
            Refund refund,
            RefundStatus newStatus) {

        if (refund.getStatus() == RefundStatus.SUCCESS) {

            throw new InvalidRefundStatusException(
                    "SUCCESS refund cannot be updated.");
        }

        if (refund.getStatus() == RefundStatus.FAILED) {

            throw new InvalidRefundStatusException(
                    "FAILED refund cannot be updated.");
        }

        if (refund.getStatus() == newStatus) {

            throw new InvalidRefundStatusException(
                    "Refund is already in "
                            + newStatus + " status.");
        }
    }

    private BigDecimal calculateTotalRefundedAmount(
            Long paymentId) {

        return refundRepository
                .findByPayment_Id(paymentId)
                .stream()
                .filter(refund ->
                        refund.getStatus() == RefundStatus.SUCCESS)
                .map(Refund::getAmount)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    private void validateRefundLimit(
            Payment payment,
            BigDecimal refundAmount) {

        BigDecimal alreadyRefunded =
                calculateTotalRefundedAmount(
                        payment.getId());

        if (alreadyRefunded
                .add(refundAmount)
                .compareTo(payment.getAmount()) > 0) {

            throw new RefundLimitExceededException(
                    "Total refund amount exceeds payment amount.");
        }
    }
        // =========================================================
    // Create Refund
    // =========================================================

    @Override
    public RefundResponse createRefund(
            RefundRequest request) {

        // =====================================================
        // Find Payment
        // =====================================================

        Payment payment =
                findPaymentByReferenceOrThrow(
                        request.getPaymentReference());

        // =====================================================
        // Business Rule Validation
        // =====================================================

        validatePaymentForRefund(payment);

        validateRefundAmount(request.getAmount());

        validateRefundLimit(
                payment,
                request.getAmount());

        // =====================================================
        // Generate Unique Refund Reference
        // =====================================================

        String refundReference;

        do {

            refundReference =
                    "ref_" + UUID.randomUUID()
                            .toString()
                            .replace("-", "");

        } while (refundRepository
                .existsByRefundReference(
                        refundReference));

        // =====================================================
        // Create Refund
        // =====================================================

        Refund refund = new Refund();

        refund.setPayment(payment);

        refund.setRefundReference(
                refundReference);

        refund.setAmount(
                request.getAmount());

        refund.setReason(
                request.getReason());

        refund.setStatus(
                RefundStatus.PENDING);

        refund.setCreatedAt(
                new Timestamp(
                        System.currentTimeMillis()));

        Refund savedRefund =
                refundRepository.save(refund);

        return mapToResponse(savedRefund);
    }
        // =========================================================
    // Get Refund By ID
    // =========================================================

    @Override
    public RefundResponse getRefundById(
            Long id) {

        Refund refund =
                findRefundByIdOrThrow(id);

        return mapToResponse(refund);
    }

    // =========================================================
    // Get Refund By Reference
    // =========================================================

    @Override
    public RefundResponse getRefundByReference(
            String refundReference) {

        Refund refund =
                findRefundByReferenceOrThrow(
                        refundReference);

        return mapToResponse(refund);
    }

    // =========================================================
    // Get All Refunds
    // =========================================================

    @Override
    public List<RefundResponse> getAllRefunds() {

        return refundRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // =========================================================
    // Get Refunds By Payment
    // =========================================================

    @Override
    public List<RefundResponse> getRefundsByPayment(
            Long paymentId) {

        return refundRepository
                .findByPayment_Id(paymentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // =========================================================
    // Get Refunds By Payment & Status
    // =========================================================

    @Override
    public List<RefundResponse> getRefundsByPaymentAndStatus(
            Long paymentId,
            RefundStatus status) {

        return refundRepository
                .findByPayment_IdAndStatus(
                        paymentId,
                        status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
        // =========================================================
    // Update Refund Status
    // =========================================================

    @Override
    public RefundResponse updateRefundStatus(
            String refundReference,
            RefundStatus newStatus) {

        // =====================================================
        // Find Refund
        // =====================================================

        Refund refund =
                findRefundByReferenceOrThrow(
                        refundReference);

        // =====================================================
        // Validate Refund Status
        // =====================================================

        validateRefundStatus(
                refund,
                newStatus);

        // =====================================================
        // Update Refund
        // =====================================================

        refund.setStatus(newStatus);

        Refund updatedRefund =
                refundRepository.save(refund);

        // =====================================================
        // Update Parent Payment
        // =====================================================

        Payment payment = refund.getPayment();

        if (newStatus == RefundStatus.SUCCESS) {

            BigDecimal totalRefunded =
                    calculateTotalRefundedAmount(
                            payment.getId());

            // Current refund is not yet included in DB
            totalRefunded =
                    totalRefunded.add(refund.getAmount());

            if (totalRefunded.compareTo(payment.getAmount()) == 0) {

                payment.setStatus(PaymentStatus.REFUNDED);

            } else {

                // Partial Refund
                payment.setStatus(PaymentStatus.SUCCESS);
            }

            payment.setUpdatedAt(
                    new Timestamp(System.currentTimeMillis()));

            paymentRepository.save(payment);
        }

        return mapToResponse(updatedRefund);
    }

    // =========================================================
    // Refund Validation
    // =========================================================

    @Override
    public boolean isRefundSuccessful(
            String refundReference) {

        Refund refund =
                findRefundByReferenceOrThrow(
                        refundReference);

        return refund.getStatus()
                == RefundStatus.SUCCESS;
    }
        // =========================================================
    // DTO Mapper
    // =========================================================

    private RefundResponse mapToResponse(
            Refund refund) {

        return new RefundResponse(

                refund.getId(),

                refund.getPayment().getId(),

                refund.getRefundReference(),

                refund.getAmount(),

                refund.getStatus(),

                refund.getReason(),

                refund.getCreatedAt()

        );
    }

}