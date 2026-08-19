package com.Payment_Gateway.service;

import java.util.List;

import com.Payment_Gateway.dto.apikey.ApiKeyCreateResponse;
import com.Payment_Gateway.dto.apikey.ApiKeyRequest;
import com.Payment_Gateway.dto.apikey.ApiKeyResponse;

public interface ApiKeyService {

    // =========================================================
    // API Key Generation
    // =========================================================

    ApiKeyCreateResponse generateApiKey(
            Long merchantId,
            ApiKeyRequest request);

    // =========================================================
    // API Key Retrieval
    // =========================================================

    ApiKeyResponse getApiKeyById(Long id);

    List<ApiKeyResponse> getAllApiKeys();

    List<ApiKeyResponse> getApiKeysByMerchant(Long merchantId);

    // =========================================================
    // API Key Status Operations
    // =========================================================

    ApiKeyCreateResponse rotateApiKey(Long id);

    ApiKeyResponse activateApiKey(Long id);

    ApiKeyResponse revokeApiKey(Long id);

    // =========================================================
    // API Key Validation
    // =========================================================

    boolean validateSecretKey(String secretKey);

}