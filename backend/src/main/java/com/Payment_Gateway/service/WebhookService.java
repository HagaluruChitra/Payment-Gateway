package com.Payment_Gateway.service;

import java.util.List;

import com.Payment_Gateway.dto.webhook.WebhookRequest;
import com.Payment_Gateway.dto.webhook.WebhookResponse;
import com.Payment_Gateway.entity.enums.WebhookStatus;

public interface WebhookService {

    // Create Webhook
    WebhookResponse createWebhook(WebhookRequest request);

    // Get Webhook
    WebhookResponse getWebhookById(Long id);

    // Get All Webhooks
    List<WebhookResponse> getAllWebhooks();

    // Merchant Webhooks
    List<WebhookResponse> getWebhooksByMerchant(Long merchantId);

    // Payment Webhooks
    List<WebhookResponse> getWebhooksByPayment(Long paymentId);

    // Update Webhook Status
    WebhookResponse updateWebhookStatus(
            Long id,
            WebhookStatus status
    );
}