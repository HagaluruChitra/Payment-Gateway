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

import com.Payment_Gateway.dto.webhook.WebhookRequest;
import com.Payment_Gateway.dto.webhook.WebhookResponse;
import com.Payment_Gateway.entity.enums.WebhookStatus;
import com.Payment_Gateway.service.WebhookService;

import jakarta.validation.Valid;
@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    private final WebhookService webhookService;

    public WebhookController(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    // Create Webhook
    @PostMapping
    public WebhookResponse createWebhook(
            @Valid @RequestBody WebhookRequest request) {

        return webhookService.createWebhook(request);
    }

    // Get Webhook By ID
    @GetMapping("/{id}")
    public WebhookResponse getWebhookById(
            @PathVariable Long id) {

        return webhookService.getWebhookById(id);
    }

    // Get All Webhooks
    @GetMapping
    public List<WebhookResponse> getAllWebhooks() {

        return webhookService.getAllWebhooks();
    }

    // Get Webhooks By Merchant
    @GetMapping("/merchant/{merchantId}")
    public List<WebhookResponse> getWebhooksByMerchant(
            @PathVariable Long merchantId) {

        return webhookService.getWebhooksByMerchant(merchantId);
    }

    // Get Webhooks By Payment
    @GetMapping("/payment/{paymentId}")
    public List<WebhookResponse> getWebhooksByPayment(
            @PathVariable Long paymentId) {

        return webhookService.getWebhooksByPayment(paymentId);
    }

    // Update Webhook Status
    @PutMapping("/{id}/status")
    public WebhookResponse updateWebhookStatus(
            @PathVariable Long id,
            @RequestParam WebhookStatus status) {

        return webhookService.updateWebhookStatus(id, status);
    }
}