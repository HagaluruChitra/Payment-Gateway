package com.Payment_Gateway.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.Payment_Gateway.dto.apikey.ApiKeyCreateResponse;
import com.Payment_Gateway.dto.apikey.ApiKeyRequest;
import com.Payment_Gateway.dto.apikey.ApiKeyResponse;
import com.Payment_Gateway.service.ApiKeyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/apikeys")
public class ApiKeyController {

    // =========================================================
    // Dependencies
    // =========================================================

    private final ApiKeyService apiKeyService;

    public ApiKeyController(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    // =========================================================
    // API Key Generation
    // =========================================================

    @PostMapping("/merchant/{merchantId}")
    public ApiKeyCreateResponse generateApiKey(
            @PathVariable Long merchantId,
            @Valid @RequestBody ApiKeyRequest request) {

        return apiKeyService.generateApiKey(merchantId, request);
    }

    // =========================================================
    // API Key Retrieval
    // =========================================================

    @GetMapping("/{id}")
    public ApiKeyResponse getApiKeyById(
            @PathVariable Long id) {

        return apiKeyService.getApiKeyById(id);
    }

    @GetMapping
    public List<ApiKeyResponse> getAllApiKeys() {

        return apiKeyService.getAllApiKeys();
    }

    @GetMapping("/merchant/{merchantId}")
    public List<ApiKeyResponse> getApiKeysByMerchant(
            @PathVariable Long merchantId) {

        return apiKeyService.getApiKeysByMerchant(merchantId);
    }

    // =========================================================
    // API Key Status Operations
    // =========================================================

    @PutMapping("/{id}/rotate")
    public ApiKeyCreateResponse rotateApiKey(
            @PathVariable Long id) {

        return apiKeyService.rotateApiKey(id);
    }

    @PutMapping("/{id}/activate")
    public ApiKeyResponse activateApiKey(
            @PathVariable Long id) {

        return apiKeyService.activateApiKey(id);
    }

    @PutMapping("/{id}/revoke")
    public ApiKeyResponse revokeApiKey(
            @PathVariable Long id) {

        return apiKeyService.revokeApiKey(id);
    }

    // =========================================================
    // API Key Validation
    // =========================================================

    @GetMapping("/validate")
    public boolean validateSecretKey(
            @RequestParam String secretKey) {

        return apiKeyService.validateSecretKey(secretKey);
    }
}