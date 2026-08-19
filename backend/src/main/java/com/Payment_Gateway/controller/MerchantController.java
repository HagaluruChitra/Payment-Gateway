package com.Payment_Gateway.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Payment_Gateway.dto.merchant.MerchantRequest;
import com.Payment_Gateway.dto.merchant.MerchantResponse;
import com.Payment_Gateway.service.MerchantService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/merchants")
public class MerchantController {

    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    // =====================================
    // Register Merchant
    // =====================================

    @PostMapping
    public MerchantResponse registerMerchant(
            @Valid @RequestBody MerchantRequest request) {

        return merchantService.registerMerchant(request);
    }

    // =====================================
    // Get Merchant By Id
    // =====================================

    @GetMapping("/{id}")
    public MerchantResponse getMerchantById(
            @PathVariable Long id) {

        return merchantService.getMerchantById(id);
    }

    // =====================================
    // Get Merchant By Email
    // =====================================

    @GetMapping("/email/{email}")
    public MerchantResponse getMerchantByEmail(
            @PathVariable String email) {

        return merchantService.getMerchantByEmail(email);
    }

    // =====================================
    // Get Merchant By Business Name
    // =====================================

    @GetMapping("/business/{businessName}")
    public MerchantResponse getMerchantByBusinessName(
            @PathVariable String businessName) {

        return merchantService.getMerchantByBusinessName(businessName);
    }

    // =====================================
    // Get All Merchants
    // =====================================

    @GetMapping
    public List<MerchantResponse> getAllMerchants() {

        return merchantService.getAllMerchants();
    }

    // =====================================
    // Get Active Merchants
    // =====================================

    @GetMapping("/status/active")
    public List<MerchantResponse> getActiveMerchants() {

        return merchantService.getActiveMerchants();
    }

    // =====================================
    // Get Inactive Merchants
    // =====================================

    @GetMapping("/status/inactive")
    public List<MerchantResponse> getInactiveMerchants() {

        return merchantService.getInactiveMerchants();
    }

    // =====================================
    // Update Merchant
    // =====================================

    @PutMapping("/{id}")
    public MerchantResponse updateMerchant(
            @PathVariable Long id,
            @Valid @RequestBody MerchantRequest request) {

        return merchantService.updateMerchant(id, request);
    }

    // =====================================
    // Activate Merchant
    // =====================================

    @PutMapping("/{id}/activate")
    public MerchantResponse activateMerchant(
            @PathVariable Long id) {

        return merchantService.activateMerchant(id);
    }

    // =====================================
    // Deactivate Merchant
    // =====================================

    @PutMapping("/{id}/deactivate")
    public MerchantResponse deactivateMerchant(
            @PathVariable Long id) {

        return merchantService.deactivateMerchant(id);
    }

    // =====================================
    // Soft Delete Merchant
    // =====================================

    @DeleteMapping("/{id}")
    public void deleteMerchant(
            @PathVariable Long id) {

        merchantService.deleteMerchant(id);
    }

    // =====================================
    // Check Merchant Status
    // =====================================

    @GetMapping("/{id}/active")
    public boolean isMerchantActive(
            @PathVariable Long id) {

        return merchantService.isMerchantActive(id);
    }

}