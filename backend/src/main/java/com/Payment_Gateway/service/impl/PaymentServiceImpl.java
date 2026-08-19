package com.Payment_Gateway.service.impl;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Payment_Gateway.dto.payment.PaymentRequest;
import com.Payment_Gateway.dto.payment.PaymentResponse;
import com.Payment_Gateway.entity.ApiKey;
import com.Payment_Gateway.entity.Merchant;
import com.Payment_Gateway.entity.Payment;
import com.Payment_Gateway.entity.enums.ApiKeyStatus;
import com.Payment_Gateway.entity.enums.MerchantStatus;
import com.Payment_Gateway.entity.enums.PaymentStatus;
import com.Payment_Gateway.exception.ApiKeyNotFoundException;
import com.Payment_Gateway.exception.InvalidApiKeyException;
import com.Payment_Gateway.exception.InvalidPaymentAmountException;
import com.Payment_Gateway.exception.InvalidPaymentStatusException;
import com.Payment_Gateway.exception.MerchantInactiveException;
import com.Payment_Gateway.exception.PaymentAlreadyCancelledException;
import com.Payment_Gateway.exception.PaymentNotFoundException;
import com.Payment_Gateway.exception.UnsupportedCurrencyException;
import com.Payment_Gateway.repository.ApiKeyRepository;
import com.Payment_Gateway.repository.PaymentRepository;
import com.Payment_Gateway.service.PaymentService;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    // =========================================================
    // Dependencies
    // =========================================================

    private final PaymentRepository paymentRepository;
    private final ApiKeyRepository apiKeyRepository;

    // =========================================================
    // Constructor
    // =========================================================

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              ApiKeyRepository apiKeyRepository) {

        this.paymentRepository = paymentRepository;
        this.apiKeyRepository = apiKeyRepository;
    }

    // =========================================================
    // Helper Methods
    // =========================================================

    private Payment findPaymentByIdOrThrow(Long id) {

        return paymentRepository.findById(id)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found with id : " + id));
    }

    private Payment findPaymentByReferenceOrThrow(
            String paymentReference) {

        return paymentRepository.findByPaymentReference(paymentReference)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found with reference : "
                                        + paymentReference));
    }

    private ApiKey findApiKeyBySecretOrThrow(
            String secretKey) {

        return apiKeyRepository.findBySecretKey(secretKey)
                .orElseThrow(() ->
                        new ApiKeyNotFoundException(
                                "Invalid Secret Key."));
    }

    // =========================================================
    // Validation Methods
    // =========================================================

    private Merchant validateMerchant(String secretKey) {

        ApiKey apiKey = findApiKeyBySecretOrThrow(secretKey);

        if (apiKey.getStatus() != ApiKeyStatus.ACTIVE) {

            throw new InvalidApiKeyException(
                    "API Key is not ACTIVE.");
        }

        Merchant merchant = apiKey.getMerchant();

        if (merchant.getStatus() != MerchantStatus.ACTIVE) {

            throw new MerchantInactiveException(
                    "Merchant is inactive.");
        }

        return merchant;
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new InvalidPaymentAmountException(
                    "Amount should be greater than zero.");
        }
    }

    private void validateCurrency(String currency) {

        if (currency == null || currency.isBlank()) {

            throw new UnsupportedCurrencyException(
                    "Currency is required.");
        }

        List<String> supportedCurrencies = List.of(
                "INR",
                "USD",
                "EUR"
        );

        if (!supportedCurrencies.contains(
                currency.toUpperCase())) {

            throw new UnsupportedCurrencyException(
                    "Unsupported Currency : " + currency);
        }
    }

    private void validateStatusTransition(
            Payment payment,
            PaymentStatus newStatus) {

        if (payment.getStatus() == PaymentStatus.SUCCESS) {

            throw new InvalidPaymentStatusException(
                    "SUCCESS payment cannot change status.");
        }

        if (payment.getStatus() == PaymentStatus.CANCELLED) {

            throw new PaymentAlreadyCancelledException(
                    "Payment is already cancelled.");
        }
    }
        // =========================================================
    // Create Payment
    // =========================================================

    @Override
    public PaymentResponse createPayment(String secretKey,
                                         String idempotencyKey,
                                         PaymentRequest request) {

        // Validate Merchant & API Key
        Merchant merchant = validateMerchant(secretKey);

        // Check Idempotency Key
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<Payment> existingPayment = paymentRepository.findByIdempotencyKey(idempotencyKey);
            if (existingPayment.isPresent()) {
                return mapToResponse(existingPayment.get());
            }
        }

        // Validate Amount
        validateAmount(request.getAmount());

        // Validate Currency
        validateCurrency(request.getCurrency());

        // Generate Unique Payment Reference
        String paymentReference;

        do {

            paymentReference =
                    "pay_" + UUID.randomUUID()
                            .toString()
                            .replace("-", "");

        } while (paymentRepository.existsByPaymentReference(
                paymentReference));

        // Generate Unique Order ID
        String orderId;

        do {

            orderId =
                    "ord_" + UUID.randomUUID()
                            .toString()
                            .replace("-", "");

        } while (paymentRepository.existsByOrderId(orderId));

        // Create Payment
        Payment payment = new Payment();

        payment.setMerchant(merchant);

        payment.setPaymentReference(paymentReference);

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            payment.setIdempotencyKey(idempotencyKey);
        }

        payment.setOrderId(orderId);

        payment.setAmount(request.getAmount());

        payment.setCurrency(
                request.getCurrency().toUpperCase());

        payment.setDescription(
                request.getDescription());

        payment.setCustomerName(
                request.getCustomerName());

        payment.setCustomerEmail(
                request.getCustomerEmail());

        payment.setCustomerPhone(
                request.getCustomerPhone());

        // Initial Status
        payment.setStatus(PaymentStatus.CREATED);

        Timestamp currentTime =
                new Timestamp(System.currentTimeMillis());

        payment.setCreatedAt(currentTime);

        payment.setUpdatedAt(currentTime);

        Payment savedPayment =
                paymentRepository.save(payment);

        /*
         * Future
         *
         * paymentTransactionService.createTransaction(savedPayment);
         *
         * auditLogService.log(
         *      "PAYMENT_CREATED",
         *      merchant.getId()
         * );
         */

        return mapToResponse(savedPayment);
    }
        // =========================================================
    // Get Payment By ID
    // =========================================================

    @Override
    public PaymentResponse getPaymentById(Long id) {

        Payment payment = findPaymentByIdOrThrow(id);

        return mapToResponse(payment);
    }

    // =========================================================
    // Get Payment By Reference
    // =========================================================

    @Override
    public PaymentResponse getPaymentByPaymentReference(
            String paymentReference) {

        Payment payment =
                findPaymentByReferenceOrThrow(paymentReference);

        return mapToResponse(payment);
    }

    // =========================================================
    // Get Payment By Order ID
    // =========================================================

    @Override
    public PaymentResponse getPaymentByOrderId(
            String orderId) {

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found with Order Id : "
                                        + orderId));

        return mapToResponse(payment);
    }

    // =========================================================
    // Get All Payments
    // =========================================================

    @Override
    public List<PaymentResponse> getAllPayments() {

        return paymentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // =========================================================
    // Get Payments By Merchant
    // =========================================================

    @Override
    public List<PaymentResponse> getPaymentsByMerchant(
            Long merchantId) {

        return paymentRepository.findByMerchant_Id(merchantId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // =========================================================
    // Get Payments By Merchant & Status
    // =========================================================

    @Override
    public List<PaymentResponse> getPaymentsByMerchantAndStatus(
            Long merchantId,
            PaymentStatus status) {

        return paymentRepository
                .findByMerchant_IdAndStatus(
                        merchantId,
                        status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
        // =========================================================
    // Update Payment Status
    // =========================================================

    @Override
    public PaymentResponse updatePaymentStatus(
            String paymentReference,
            PaymentStatus newStatus) {

        Payment payment =
                findPaymentByReferenceOrThrow(paymentReference);

        // Validate Status Transition
        validateStatusTransition(payment, newStatus);

        payment.setStatus(newStatus);

        payment.setUpdatedAt(
                new Timestamp(System.currentTimeMillis())
        );

        Payment updatedPayment =
                paymentRepository.save(payment);

        /*
         * Future
         *
         * paymentTransactionService.createTransaction(updatedPayment);
         *
         * auditLogService.log(
         *      "PAYMENT_STATUS_UPDATED",
         *      payment.getMerchant().getId()
         * );
         */

        return mapToResponse(updatedPayment);
    }

    // =========================================================
    // Cancel Payment
    // =========================================================

    @Override
    public PaymentResponse cancelPayment(
            String paymentReference) {

        Payment payment =
                findPaymentByReferenceOrThrow(paymentReference);

        // Already Cancelled
        if (payment.getStatus() == PaymentStatus.CANCELLED) {

            throw new PaymentAlreadyCancelledException(
                    "Payment is already cancelled.");
        }

        // Cannot cancel successful payment
        if (payment.getStatus() == PaymentStatus.SUCCESS) {

            throw new InvalidPaymentStatusException(
                    "Successful payment cannot be cancelled.");
        }

        payment.setStatus(PaymentStatus.CANCELLED);

        payment.setUpdatedAt(
                new Timestamp(System.currentTimeMillis())
        );

        Payment updatedPayment =
                paymentRepository.save(payment);

        /*
         * Future
         *
         * auditLogService.createLog(
         *      "PAYMENT_CANCELLED"
         * );
         */

        return mapToResponse(updatedPayment);
    }

    // =========================================================
    // Payment Validation
    // =========================================================

    @Override
    public boolean isPaymentSuccessful(
            String paymentReference) {

        Payment payment =
                findPaymentByReferenceOrThrow(paymentReference);

        return payment.getStatus() == PaymentStatus.SUCCESS;
    }
        // =========================================================
    // DTO Mapper
    // =========================================================

    private PaymentResponse mapToResponse(Payment payment) {

        return new PaymentResponse(

                payment.getId(),

                payment.getPaymentReference(),

                payment.getMerchant().getId(),

                payment.getAmount(),

                payment.getCurrency(),

                payment.getCustomerName(),

                payment.getCustomerEmail(),

                payment.getCustomerPhone(),

                payment.getDescription(),

                payment.getStatus(),

                payment.getCreatedAt()
        );
    }

}