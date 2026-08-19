package com.Payment_Gateway.service.impl;

import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Payment_Gateway.dto.merchant.MerchantRequest;
import com.Payment_Gateway.dto.merchant.MerchantResponse;
import com.Payment_Gateway.entity.Merchant;
import com.Payment_Gateway.entity.enums.MerchantStatus;
import com.Payment_Gateway.exception.DuplicateBusinessNameException;
import com.Payment_Gateway.exception.DuplicateEmailException;
import com.Payment_Gateway.exception.DuplicatePhoneException;
import com.Payment_Gateway.exception.MerchantAlreadyActiveException;
import com.Payment_Gateway.exception.MerchantAlreadyInactiveException;
import com.Payment_Gateway.exception.MerchantNotFoundException;
import com.Payment_Gateway.repository.MerchantRepository;
import com.Payment_Gateway.service.MerchantService;

@Service
@Transactional
public class MerchantServiceImpl implements MerchantService {

    // =========================================================
    // Dependencies
    // =========================================================

    private final MerchantRepository merchantRepository;

    private final PasswordEncoder passwordEncoder;

    // =========================================================
    // Constructor
    // =========================================================

    public MerchantServiceImpl(
            MerchantRepository merchantRepository,
            PasswordEncoder passwordEncoder) {
        this.merchantRepository = merchantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // =========================================================
    // Helper Methods
    // =========================================================

    /**
     * Returns Merchant if present.
     * Otherwise throws MerchantNotFoundException.
     */
    private Merchant findMerchantByIdOrThrow(Long id) {

        return merchantRepository.findById(id)
                .orElseThrow(() ->
                        new MerchantNotFoundException(
                                "Merchant not found with id : " + id));
    }

    /**
     * Validates merchant registration request.
     */
    private void validateMerchantRegistration(MerchantRequest request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }

        if (merchantRepository.existsByBusinessName(request.getBusinessName())) {

            throw new DuplicateBusinessNameException(
                    "Business name '" + request.getBusinessName()
                            + "' already exists.");
        }

        if (merchantRepository.existsByEmail(request.getEmail())) {

            throw new DuplicateEmailException(
                    "Email '" + request.getEmail()
                            + "' already exists.");
        }

        if (merchantRepository.existsByPhone(request.getPhone())) {

            throw new DuplicatePhoneException(
                    "Phone number '" + request.getPhone()
                            + "' already exists.");
        }
    }

    /**
     * Validates merchant update request.
     */
    private void validateMerchantUpdate(Merchant merchant,
                                        MerchantRequest request) {

        if (!merchant.getBusinessName()
                .equalsIgnoreCase(request.getBusinessName())
                && merchantRepository.existsByBusinessName(
                        request.getBusinessName())) {

            throw new DuplicateBusinessNameException(
                    "Business name '" + request.getBusinessName()
                            + "' already exists.");
        }

        if (!merchant.getEmail()
                .equalsIgnoreCase(request.getEmail())
                && merchantRepository.existsByEmail(
                        request.getEmail())) {

            throw new DuplicateEmailException(
                    "Email '" + request.getEmail()
                            + "' already exists.");
        }

        if (!merchant.getPhone()
                .equals(request.getPhone())
                && merchantRepository.existsByPhone(
                        request.getPhone())) {

            throw new DuplicatePhoneException(
                    "Phone number '" + request.getPhone()
                            + "' already exists.");
        }
    }
        // =========================================================
    // Merchant Registration Operations
    // =========================================================

    @Override
    public MerchantResponse registerMerchant(MerchantRequest request) {

        // Validate Request
        validateMerchantRegistration(request);

        Merchant merchant = new Merchant();

        merchant.setBusinessName(request.getBusinessName());
        merchant.setContactName(request.getContactName());
        merchant.setEmail(request.getEmail());
        merchant.setPhone(request.getPhone());
        merchant.setPassword(passwordEncoder.encode(request.getPassword()));

        // Default Status
        merchant.setStatus(MerchantStatus.ACTIVE);

        Timestamp currentTime = new Timestamp(System.currentTimeMillis());

        merchant.setCreatedAt(currentTime);
        merchant.setUpdatedAt(currentTime);

        Merchant savedMerchant = merchantRepository.save(merchant);

        /*
         * Future:
         * auditLogService.log(
         *      "MERCHANT_REGISTERED",
         *      savedMerchant.getId()
         * );
         */

        return mapToMerchantResponse(savedMerchant);
    }

    // =========================================================
    // Merchant Retrieval Operations
    // =========================================================

    @Override
    public MerchantResponse getMerchantById(Long id) {

        Merchant merchant = findMerchantByIdOrThrow(id);

        return mapToMerchantResponse(merchant);
    }

    @Override
    public MerchantResponse getMerchantByEmail(String email) {

        Merchant merchant = merchantRepository.findByEmail(email)
                .orElseThrow(() ->
                        new MerchantNotFoundException(
                                "Merchant not found with email : " + email));

        return mapToMerchantResponse(merchant);
    }

    @Override
    public MerchantResponse getMerchantByBusinessName(String businessName) {

        Merchant merchant = merchantRepository.findByBusinessName(businessName)
                .orElseThrow(() ->
                        new MerchantNotFoundException(
                                "Merchant not found with business name : "
                                        + businessName));

        return mapToMerchantResponse(merchant);
    }

    @Override
    public List<MerchantResponse> getAllMerchants() {

        return merchantRepository.findAll()
                .stream()
                .map(this::mapToMerchantResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MerchantResponse> getActiveMerchants() {

        return merchantRepository.findByStatus(MerchantStatus.ACTIVE)
                .stream()
                .map(this::mapToMerchantResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MerchantResponse> getInactiveMerchants() {

        return merchantRepository.findByStatus(MerchantStatus.INACTIVE)
                .stream()
                .map(this::mapToMerchantResponse)
                .collect(Collectors.toList());
    }
        // =========================================================
    // Merchant Update Operations
    // =========================================================

    @Override
    public MerchantResponse updateMerchant(Long id,
                                           MerchantRequest request) {

        Merchant merchant = findMerchantByIdOrThrow(id);

        // Validate duplicate business rules
        validateMerchantUpdate(merchant, request);

        merchant.setBusinessName(request.getBusinessName());
        merchant.setContactName(request.getContactName());
        merchant.setEmail(request.getEmail());
        merchant.setPhone(request.getPhone());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            merchant.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        merchant.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        Merchant updatedMerchant = merchantRepository.save(merchant);

        /*
         * Future:
         *
         * auditLogService.log(
         *      "MERCHANT_UPDATED",
         *      updatedMerchant.getId()
         * );
         */

        return mapToMerchantResponse(updatedMerchant);
    }

    // =========================================================
    // Merchant Status Operations
    // =========================================================

    @Override
    public MerchantResponse activateMerchant(Long id) {

        Merchant merchant = findMerchantByIdOrThrow(id);

        if (merchant.getStatus() == MerchantStatus.ACTIVE) {
            throw new MerchantAlreadyActiveException(
                    "Merchant is already ACTIVE.");
        }

        merchant.setStatus(MerchantStatus.ACTIVE);
        merchant.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        Merchant updatedMerchant = merchantRepository.save(merchant);

        /*
         * Future:
         *
         * auditLogService.log(
         *      "MERCHANT_ACTIVATED",
         *      updatedMerchant.getId()
         * );
         */

        return mapToMerchantResponse(updatedMerchant);
    }
        // =========================================================
    // Merchant Deactivation Operations
    // =========================================================

    @Override
    public MerchantResponse deactivateMerchant(Long id) {

        Merchant merchant = findMerchantByIdOrThrow(id);

        if (merchant.getStatus() == MerchantStatus.INACTIVE) {

            throw new MerchantAlreadyInactiveException(
                    "Merchant is already INACTIVE.");
        }

        /*
         * =====================================================
         * Future Business Rules
         * =====================================================
         *
         * 1. Check Pending Payments
         * 2. Check Processing Payments
         * 3. Check Active API Keys
         *
         * If any condition fails,
         * throw the corresponding exception.
         */

        merchant.setStatus(MerchantStatus.INACTIVE);
        merchant.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        Merchant updatedMerchant = merchantRepository.save(merchant);

        /*
         * Future:
         *
         * auditLogService.log(
         *      "MERCHANT_DEACTIVATED",
         *      updatedMerchant.getId()
         * );
         */

        return mapToMerchantResponse(updatedMerchant);
    }

    // =========================================================
    // Merchant Delete Operations (Soft Delete)
    // =========================================================

    @Override
    public void deleteMerchant(Long id) {

        Merchant merchant = findMerchantByIdOrThrow(id);

        /*
         * =====================================================
         * Future Business Rules
         * =====================================================
         *
         * if (merchant has Payments)
         *      throw Exception;
         *
         * if (merchant has Refunds)
         *      throw Exception;
         *
         * if (merchant has Transactions)
         *      throw Exception;
         */

        // Soft Delete

        merchant.setStatus(MerchantStatus.INACTIVE);
        merchant.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        merchantRepository.save(merchant);

        /*
         * Future:
         *
         * auditLogService.log(
         *      "MERCHANT_DELETED",
         *      merchant.getId()
         * );
         */
    }

    // =========================================================
    // Merchant Status Check
    // =========================================================

    @Override
    public boolean isMerchantActive(Long id) {

        Merchant merchant = findMerchantByIdOrThrow(id);

        return merchant.getStatus() == MerchantStatus.ACTIVE;
    }
        // =========================================================
    // DTO Mapper
    // =========================================================

    /**
     * Converts Merchant Entity to MerchantResponse DTO.
     */
    private MerchantResponse mapToMerchantResponse(Merchant merchant) {

        MerchantResponse response = new MerchantResponse();

        response.setId(merchant.getId());
        response.setBusinessName(merchant.getBusinessName());
        response.setContactName(merchant.getContactName());
        response.setEmail(merchant.getEmail());
        response.setPhone(merchant.getPhone());
        response.setStatus(merchant.getStatus());

        return response;
    }

}
