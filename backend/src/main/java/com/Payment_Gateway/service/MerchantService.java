package com.Payment_Gateway.service;

import java.util.List;

import com.Payment_Gateway.dto.merchant.MerchantRequest;
import com.Payment_Gateway.dto.merchant.MerchantResponse;

public interface MerchantService {

    // ==========================
    // Merchant Registration
    // ==========================

    MerchantResponse registerMerchant(MerchantRequest request);

    // ==========================
    // Merchant Retrieval
    // ==========================

    MerchantResponse getMerchantById(Long id);

    List<MerchantResponse> getAllMerchants();

    MerchantResponse getMerchantByEmail(String email);

    MerchantResponse getMerchantByBusinessName(String businessName);

    List<MerchantResponse> getActiveMerchants();

    List<MerchantResponse> getInactiveMerchants();

    // ==========================
    // Merchant Management
    // ==========================

    MerchantResponse updateMerchant(Long id, MerchantRequest request);

    MerchantResponse activateMerchant(Long id);

    MerchantResponse deactivateMerchant(Long id);

    // Soft Delete
    void deleteMerchant(Long id);

    // ==========================
    // Merchant Validation
    // ==========================

    boolean isMerchantActive(Long id);

}