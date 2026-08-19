package com.Payment_Gateway.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.Payment_Gateway.entity.ApiKey;
import com.Payment_Gateway.entity.enums.ApiKeyStatus;
import com.Payment_Gateway.entity.enums.Environment;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    // =========================================================
    // Merchant Queries
    // =========================================================

    List<ApiKey> findByMerchant_Id(Long merchantId);

    // =========================================================
    // Key Queries
    // =========================================================

    Optional<ApiKey> findByPublicKey(String publicKey);

    Optional<ApiKey> findBySecretKey(String secretKey);

    // =========================================================
    // Status Queries
    // =========================================================

    List<ApiKey> findByStatus(ApiKeyStatus status);

    // =========================================================
    // Environment Queries
    // =========================================================

    List<ApiKey> findByEnvironment(Environment environment);

    // =========================================================
    // Business Rule Queries
    // =========================================================

    boolean existsByMerchant_IdAndEnvironmentAndStatus(
            Long merchantId,
            Environment environment,
            ApiKeyStatus status
    );

    Optional<ApiKey> findByMerchant_IdAndEnvironmentAndStatus(
            Long merchantId,
            Environment environment,
            ApiKeyStatus status
    );
}