package com.Payment_Gateway.service.impl;

import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Payment_Gateway.dto.webhook.WebhookRequest;
import com.Payment_Gateway.dto.webhook.WebhookResponse;
import com.Payment_Gateway.entity.Merchant;
import com.Payment_Gateway.entity.Payment;
import com.Payment_Gateway.entity.Webhook;
import com.Payment_Gateway.entity.enums.WebhookStatus;
import com.Payment_Gateway.repository.MerchantRepository;
import com.Payment_Gateway.repository.PaymentRepository;
import com.Payment_Gateway.repository.WebhookRepository;
import com.Payment_Gateway.service.WebhookService;

@Service
@Transactional
public class WebhookServiceImpl implements WebhookService {

    private final WebhookRepository webhookRepository;
    private final MerchantRepository merchantRepository;
    private final PaymentRepository paymentRepository;

    public WebhookServiceImpl(WebhookRepository webhookRepository,
                              MerchantRepository merchantRepository,
                              PaymentRepository paymentRepository) {

        this.webhookRepository = webhookRepository;
        this.merchantRepository = merchantRepository;
        this.paymentRepository = paymentRepository;
    }

    // ==========================
    // Helper Methods
    // ==========================

    private Merchant findMerchant(Long merchantId) {

        return merchantRepository.findById(merchantId)
                .orElseThrow(() ->
                        new RuntimeException("Merchant not found"));
    }

    private Payment findPayment(String paymentReference) {

        return paymentRepository.findByPaymentReference(paymentReference)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));
    }

    private Webhook findWebhook(Long id) {

        return webhookRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Webhook not found"));
    }

    // ==========================
    // Create Webhook
    // ==========================

    @Override
    public WebhookResponse createWebhook(WebhookRequest request) {

        Merchant merchant = findMerchant(request.getMerchantId());

        Payment payment = findPayment(request.getPaymentReference());

        Webhook webhook = new Webhook();

        webhook.setMerchant(merchant);

        webhook.setPayment(payment);

        webhook.setEventType(request.getEventType());

        webhook.setPayload(request.getPayload());

        webhook.setStatus(WebhookStatus.PENDING);

        webhook.setCreatedAt(
                new Timestamp(System.currentTimeMillis())
        );

        Webhook savedWebhook = webhookRepository.save(webhook);

        return convertToResponse(savedWebhook);
    }

    // ==========================
    // Get Webhook By ID
    // ==========================

    @Override
    public WebhookResponse getWebhookById(Long id) {

        return convertToResponse(findWebhook(id));
    }

    // ==========================
    // Get All Webhooks
    // ==========================

    @Override
    public List<WebhookResponse> getAllWebhooks() {

        return webhookRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // ==========================
    // Get Webhooks By Merchant
    // ==========================

    @Override
    public List<WebhookResponse> getWebhooksByMerchant(Long merchantId) {

        return webhookRepository.findByMerchant_Id(merchantId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // ==========================
    // Get Webhooks By Payment
    // ==========================

    @Override
    public List<WebhookResponse> getWebhooksByPayment(Long paymentId) {

        return webhookRepository.findByPayment_Id(paymentId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
        // ==========================
    // Update Webhook Status
    // ==========================

    @Override
    public WebhookResponse updateWebhookStatus(
            Long id,
            WebhookStatus status) {

        Webhook webhook = findWebhook(id);

        webhook.setStatus(status);

        Webhook updatedWebhook = webhookRepository.save(webhook);

        return convertToResponse(updatedWebhook);
    }

    // ==========================
    // DTO Mapping
    // ==========================

    private WebhookResponse convertToResponse(Webhook webhook) {

        return new WebhookResponse(

                webhook.getId(),

                webhook.getMerchant().getId(),

                webhook.getPayment().getId(),

                webhook.getEventType(),

                webhook.getPayload(),

                webhook.getStatus(),

                webhook.getCreatedAt()
        );
    }

}