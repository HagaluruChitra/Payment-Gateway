package com.Payment_Gateway.service.impl;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Payment_Gateway.dto.apikey.ApiKeyCreateResponse;
import com.Payment_Gateway.dto.apikey.ApiKeyRequest;
import com.Payment_Gateway.dto.apikey.ApiKeyResponse;
import com.Payment_Gateway.entity.ApiKey;
import com.Payment_Gateway.entity.Merchant;
import com.Payment_Gateway.entity.enums.ApiKeyStatus;
import com.Payment_Gateway.entity.enums.Environment;
import com.Payment_Gateway.entity.enums.MerchantStatus;
import com.Payment_Gateway.exception.ApiKeyAlreadyActiveException;
import com.Payment_Gateway.exception.ApiKeyAlreadyRevokedException;
import com.Payment_Gateway.exception.ApiKeyNotFoundException;
import com.Payment_Gateway.exception.DuplicateProductionKeyException;
import com.Payment_Gateway.exception.DuplicateTestKeyException;
import com.Payment_Gateway.exception.MerchantInactiveException;
import com.Payment_Gateway.exception.MerchantNotFoundException;
import com.Payment_Gateway.repository.ApiKeyRepository;
import com.Payment_Gateway.repository.MerchantRepository;
import com.Payment_Gateway.service.ApiKeyService;

@Service
@Transactional
public class ApiKeyServiceImpl implements ApiKeyService {

    // =========================================================
    // Dependencies
    // =========================================================

    private final ApiKeyRepository apiKeyRepository;
    private final MerchantRepository merchantRepository;

    // =========================================================
    // Constructor
    // =========================================================

    public ApiKeyServiceImpl(ApiKeyRepository apiKeyRepository,
                             MerchantRepository merchantRepository) {

        this.apiKeyRepository = apiKeyRepository;
        this.merchantRepository = merchantRepository;
    }

    // =========================================================
    // Helper Methods
    // =========================================================

    private Merchant findMerchantByIdOrThrow(Long merchantId) {

        return merchantRepository.findById(merchantId)
                .orElseThrow(() ->
                        new MerchantNotFoundException(
                                "Merchant not found with id : " + merchantId));
    }

    private ApiKey findApiKeyByIdOrThrow(Long id) {

        return apiKeyRepository.findById(id)
                .orElseThrow(() ->
                        new ApiKeyNotFoundException(
                                "API Key not found with id : " + id));
    }

    // =========================================================
    // Validation Methods
    // =========================================================

    private void validateMerchant(Merchant merchant) {

        if (merchant.getStatus() != MerchantStatus.ACTIVE) {

            throw new MerchantInactiveException(
                    "Merchant is inactive.");
        }
    }

    private void validateEnvironment(Long merchantId,
                                     Environment environment) {

        boolean alreadyExists =
                apiKeyRepository.existsByMerchant_IdAndEnvironmentAndStatus(
                        merchantId,
                        environment,
                        ApiKeyStatus.ACTIVE
                );

        if (!alreadyExists) {
            return;
        }

        if (environment == Environment.TEST) {

            throw new DuplicateTestKeyException(
                    "Merchant already has an ACTIVE TEST API Key.");
        }

        throw new DuplicateProductionKeyException(
                "Merchant already has an ACTIVE PRODUCTION API Key.");
    }

    private void validateActivation(ApiKey apiKey) {

        if (apiKey.getStatus() == ApiKeyStatus.ACTIVE) {

            throw new ApiKeyAlreadyActiveException(
                    "API Key is already ACTIVE.");
        }
    }

    private void validateRevocation(ApiKey apiKey) {

        if (apiKey.getStatus() == ApiKeyStatus.REVOKED) {

            throw new ApiKeyAlreadyRevokedException(
                    "API Key is already REVOKED.");
        }
    }

    private void validateRotation(ApiKey apiKey) {

        validateMerchant(apiKey.getMerchant());

        if (apiKey.getStatus() != ApiKeyStatus.ACTIVE) {

            throw new ApiKeyAlreadyRevokedException(
                    "Only ACTIVE API Keys can be rotated.");
        }
    }
        // =========================================================
    // Generate API Key
    // =========================================================

    @Override
    public ApiKeyCreateResponse generateApiKey(Long merchantId,
                                               ApiKeyRequest request) {

        // Find Merchant
        Merchant merchant = findMerchantByIdOrThrow(merchantId);

        // Merchant must be ACTIVE
        validateMerchant(merchant);

        // Merchant should not already have an ACTIVE
        // API Key for the requested environment
        validateEnvironment(
                merchantId,
                request.getEnvironment()
        );

        // Create API Key
        ApiKey apiKey = new ApiKey();

        apiKey.setMerchant(merchant);

        // Generate Public Key
        apiKey.setPublicKey(
                "pk_" + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
        );

        // Generate Secret Key
        apiKey.setSecretKey(
                "sk_" + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
        );

        apiKey.setEnvironment(request.getEnvironment());

        apiKey.setStatus(ApiKeyStatus.ACTIVE);

        apiKey.setCreatedAt(
                new Timestamp(System.currentTimeMillis())
        );

        ApiKey savedApiKey =
                apiKeyRepository.save(apiKey);

        /*
         * Future
         *
         * auditLogService.log(
         *      "API_KEY_GENERATED",
         *      merchant.getId()
         * );
         */

        return mapToCreateResponse(savedApiKey);
    }

    // =========================================================
    // API Key Retrieval
    // =========================================================

    @Override
    public ApiKeyResponse getApiKeyById(Long id) {

        ApiKey apiKey =
                findApiKeyByIdOrThrow(id);

        return mapToResponse(apiKey);
    }

    @Override
    public List<ApiKeyResponse> getAllApiKeys() {

        return apiKeyRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ApiKeyResponse> getApiKeysByMerchant(Long merchantId) {

        findMerchantByIdOrThrow(merchantId);

        return apiKeyRepository.findByMerchant_Id(merchantId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
        // =========================================================
    // API Key Status Operations
    // =========================================================

    @Override
    public ApiKeyCreateResponse rotateApiKey(Long id) {

        ApiKey apiKey = findApiKeyByIdOrThrow(id);

        // Validation
        validateRotation(apiKey);

        // Generate New Public Key
        apiKey.setPublicKey(
                "pk_" + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
        );

        // Generate New Secret Key
        apiKey.setSecretKey(
                "sk_" + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
        );

        apiKey.setCreatedAt(
                new Timestamp(System.currentTimeMillis())
        );

        ApiKey updatedApiKey =
                apiKeyRepository.save(apiKey);

        /*
         * Future
         *
         * auditLogService.log(
         *      "API_KEY_ROTATED",
         *      apiKey.getMerchant().getId()
         * );
         */

        return mapToCreateResponse(updatedApiKey);
    }

    @Override
    public ApiKeyResponse activateApiKey(Long id) {

        ApiKey apiKey = findApiKeyByIdOrThrow(id);

        validateMerchant(apiKey.getMerchant());

        validateActivation(apiKey);

        apiKey.setStatus(ApiKeyStatus.ACTIVE);

        ApiKey updatedApiKey =
                apiKeyRepository.save(apiKey);

        /*
         * Future
         *
         * auditLogService.log(
         *      "API_KEY_ACTIVATED",
         *      apiKey.getMerchant().getId()
         * );
         */

        return mapToResponse(updatedApiKey);
    }

    @Override
    public ApiKeyResponse revokeApiKey(Long id) {

        ApiKey apiKey = findApiKeyByIdOrThrow(id);

        validateMerchant(apiKey.getMerchant());

        validateRevocation(apiKey);

        apiKey.setStatus(ApiKeyStatus.REVOKED);

        ApiKey updatedApiKey =
                apiKeyRepository.save(apiKey);

        /*
         * Future
         *
         * auditLogService.log(
         *      "API_KEY_REVOKED",
         *      apiKey.getMerchant().getId()
         * );
         */

        return mapToResponse(updatedApiKey);
    }
        // =========================================================
    // API Key Validation
    // =========================================================

    @Override
    public boolean validateSecretKey(String secretKey) {

        ApiKey apiKey = apiKeyRepository.findBySecretKey(secretKey)
                .orElse(null);

        // Secret Key does not exist
        if (apiKey == null) {
            return false;
        }

        // Merchant must be ACTIVE
        if (apiKey.getMerchant().getStatus() != MerchantStatus.ACTIVE) {
            return false;
        }

        // API Key must be ACTIVE
        if (apiKey.getStatus() != ApiKeyStatus.ACTIVE) {
            return false;
        }

        return true;
    }

    // =========================================================
    // DTO Mapper
    // =========================================================

    private ApiKeyResponse mapToResponse(ApiKey apiKey) {

        return new ApiKeyResponse(

                apiKey.getId(),

                apiKey.getMerchant().getId(),

                apiKey.getPublicKey(),

                apiKey.getEnvironment(),

                apiKey.getStatus(),

                apiKey.getCreatedAt()
        );
    }

    private ApiKeyCreateResponse mapToCreateResponse(ApiKey apiKey) {

        return new ApiKeyCreateResponse(

                apiKey.getId(),

                apiKey.getMerchant().getId(),

                apiKey.getPublicKey(),

                apiKey.getSecretKey(),

                apiKey.getEnvironment(),

                apiKey.getStatus(),

                apiKey.getCreatedAt()
        );
    }

}
