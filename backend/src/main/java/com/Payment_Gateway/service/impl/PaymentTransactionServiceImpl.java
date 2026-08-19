package com.Payment_Gateway.service.impl;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Payment_Gateway.dto.PaymentTransaction.PaymentTransactionRequest;
import com.Payment_Gateway.dto.PaymentTransaction.PaymentTransactionResponse;
import com.Payment_Gateway.entity.Payment;
import com.Payment_Gateway.entity.PaymentTransaction;
import com.Payment_Gateway.entity.enums.PaymentStatus;
import com.Payment_Gateway.entity.enums.TransactionStatus;
import com.Payment_Gateway.exception.InvalidPaymentStatusException;
import com.Payment_Gateway.exception.InvalidTransactionAmountException;
import com.Payment_Gateway.exception.InvalidTransactionStatusException;
import com.Payment_Gateway.exception.PaymentNotFoundException;
import com.Payment_Gateway.exception.TransactionNotFoundException;
import com.Payment_Gateway.repository.PaymentRepository;
import com.Payment_Gateway.repository.PaymentTransactionRepository;
import com.Payment_Gateway.service.PaymentTransactionService;

@Service
@Transactional
public class PaymentTransactionServiceImpl
        implements PaymentTransactionService {

    // =========================================================
    // Dependencies
    // =========================================================

    private final PaymentTransactionRepository transactionRepository;
    private final PaymentRepository paymentRepository;

    // =========================================================
    // Constructor
    // =========================================================

    public PaymentTransactionServiceImpl(
            PaymentTransactionRepository transactionRepository,
            PaymentRepository paymentRepository) {

        this.transactionRepository = transactionRepository;
        this.paymentRepository = paymentRepository;
    }

    // =========================================================
    // Helper Methods
    // =========================================================

    private Payment findPaymentByReferenceOrThrow(
            String paymentReference) {

        return paymentRepository.findByPaymentReference(paymentReference)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found : " + paymentReference));
    }

    private PaymentTransaction findTransactionByIdOrThrow(
            Long id) {

        return transactionRepository.findById(id)
                .orElseThrow(() ->
                        new TransactionNotFoundException(
                                "Transaction not found with id : " + id));
    }

    private PaymentTransaction findTransactionByGatewayIdOrThrow(
            String gatewayTransactionId) {

        return transactionRepository
                .findByGatewayTransactionId(gatewayTransactionId)
                .orElseThrow(() ->
                        new TransactionNotFoundException(
                                "Transaction not found : "
                                        + gatewayTransactionId));
    }

    // =========================================================
    // Validation Methods
    // =========================================================

    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new InvalidTransactionAmountException(
                    "Transaction amount must be greater than zero.");
        }
    }

    private void validatePayment(Payment payment) {

        if (payment.getStatus() == PaymentStatus.CANCELLED) {

            throw new InvalidPaymentStatusException(
                    "Cannot create transaction for a cancelled payment.");
        }
    }

    private void validateTransactionStatus(
            PaymentTransaction transaction,
            TransactionStatus newStatus) {

        if (transaction.getStatus() == TransactionStatus.SUCCESS) {

            throw new InvalidTransactionStatusException(
                    "SUCCESS transaction cannot be updated.");
        }

        if (transaction.getStatus() == TransactionStatus.FAILED) {

            throw new InvalidTransactionStatusException(
                    "FAILED transaction cannot be updated.");
        }

        if (transaction.getStatus() == newStatus) {

            throw new InvalidTransactionStatusException(
                    "Transaction is already in "
                            + newStatus + " status.");
        }
    }
        // =========================================================
    // Create Transaction
    // =========================================================

    @Override
    public PaymentTransactionResponse createTransaction(
            PaymentTransactionRequest request) {

        // =====================================================
        // Find Payment
        // =====================================================

        Payment payment =
                findPaymentByReferenceOrThrow(
                        request.getPaymentReference());

        // =====================================================
        // Business Rule Validation
        // =====================================================

        validatePayment(payment);

        validateAmount(payment.getAmount());

        // =====================================================
        // Generate Unique Gateway Transaction Id
        // =====================================================

        String gatewayTransactionId;

        do {

            gatewayTransactionId =
                    "txn_" + UUID.randomUUID()
                            .toString()
                            .replace("-", "");

        } while (transactionRepository
                .existsByGatewayTransactionId(
                        gatewayTransactionId));

        // =====================================================
        // Create Transaction
        // =====================================================

        PaymentTransaction transaction =
                new PaymentTransaction();

        transaction.setPayment(payment);

        transaction.setGatewayTransactionId(
                gatewayTransactionId);

        transaction.setPaymentMethod(
                request.getPaymentMethod());

        transaction.setAmount(
                payment.getAmount());

        transaction.setStatus(
                TransactionStatus.INITIATED);

        transaction.setGatewayResponse(
                "Transaction Initiated");

        transaction.setCreatedAt(
                new Timestamp(System.currentTimeMillis()));

        PaymentTransaction savedTransaction =
                transactionRepository.save(transaction);

        return mapToResponse(savedTransaction);
    }
        // =========================================================
    // Get Transaction By ID
    // =========================================================

    @Override
    public PaymentTransactionResponse getTransactionById(
            Long id) {

        PaymentTransaction transaction =
                findTransactionByIdOrThrow(id);

        return mapToResponse(transaction);
    }

    // =========================================================
    // Get Transaction By Gateway Transaction ID
    // =========================================================

    @Override
public PaymentTransactionResponse getTransactionByReference(
        String transactionReference) {

    PaymentTransaction transaction =
            findTransactionByGatewayIdOrThrow(transactionReference);

    return mapToResponse(transaction);
}
    // =========================================================
    // Get All Transactions
    // =========================================================

    @Override
    public List<PaymentTransactionResponse> getAllTransactions() {

        return transactionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // =========================================================
    // Get Transactions By Payment
    // =========================================================

    @Override
    public List<PaymentTransactionResponse> getTransactionsByPayment(
            Long paymentId) {

        return transactionRepository
                .findByPayment_Id(paymentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // =========================================================
    // Get Transactions By Payment & Status
    // =========================================================

    @Override
    public List<PaymentTransactionResponse>
            getTransactionsByPaymentAndStatus(
                    Long paymentId,
                    TransactionStatus status) {

        return transactionRepository
                .findByPayment_IdAndStatus(
                        paymentId,
                        status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
        // =========================================================
    // Update Transaction Status
    // =========================================================

    @Override
    public PaymentTransactionResponse updateTransactionStatus(
            String gatewayTransactionId,
            TransactionStatus newStatus,
            String gatewayResponse) {

        // =====================================================
        // Find Transaction
        // =====================================================

        PaymentTransaction transaction =
                findTransactionByGatewayIdOrThrow(
                        gatewayTransactionId);

        // =====================================================
        // Validate Status Transition
        // =====================================================

        validateTransactionStatus(
                transaction,
                newStatus);

        // =====================================================
        // Update Transaction
        // =====================================================

        transaction.setStatus(newStatus);

        transaction.setGatewayResponse(
                gatewayResponse);

        // =====================================================
        // Update Parent Payment
        // =====================================================

        Payment payment = transaction.getPayment();

        if (newStatus == TransactionStatus.SUCCESS) {

            payment.setStatus(PaymentStatus.SUCCESS);

        }
        else if (newStatus == TransactionStatus.FAILED) {

            payment.setStatus(PaymentStatus.FAILED);

        }
        else if (newStatus == TransactionStatus.PENDING) {

            payment.setStatus(PaymentStatus.PENDING);

        }

        payment.setUpdatedAt(
                new Timestamp(System.currentTimeMillis()));

        paymentRepository.save(payment);

        PaymentTransaction updatedTransaction =
                transactionRepository.save(transaction);

        return mapToResponse(updatedTransaction);
    }

    // =========================================================
    // Transaction Validation
    // =========================================================

    @Override
    public boolean isTransactionSuccessful(
            String gatewayTransactionId) {

        PaymentTransaction transaction =
                findTransactionByGatewayIdOrThrow(
                        gatewayTransactionId);

        return transaction.getStatus()
                == TransactionStatus.SUCCESS;
    }
        // =========================================================
    // DTO Mapper
    // =========================================================

    private PaymentTransactionResponse mapToResponse(
            PaymentTransaction transaction) {

        return new PaymentTransactionResponse(

                transaction.getId(),

                transaction.getPayment().getId(),

                transaction.getGatewayTransactionId(),

                transaction.getPaymentMethod(),

                transaction.getAmount(),

                transaction.getStatus(),

                transaction.getGatewayResponse(),

                transaction.getCreatedAt()

        );
    }

}
