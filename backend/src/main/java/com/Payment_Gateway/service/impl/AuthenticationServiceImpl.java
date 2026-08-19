package com.Payment_Gateway.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Payment_Gateway.dto.auth.LoginRequest;
import com.Payment_Gateway.dto.auth.LoginResponse;
import com.Payment_Gateway.entity.Merchant;
import com.Payment_Gateway.entity.enums.MerchantStatus;
import com.Payment_Gateway.exception.AuthenticationFailedException;
import com.Payment_Gateway.exception.MerchantNotFoundException;
import com.Payment_Gateway.repository.MerchantRepository;
import com.Payment_Gateway.security.JwtService;
import com.Payment_Gateway.service.AuthenticationService;

@Service
@Transactional
public class AuthenticationServiceImpl
        implements AuthenticationService {

    // =========================================================
    // Dependencies
    // =========================================================

    private final MerchantRepository merchantRepository;

    private final JwtService jwtService;

    private final PasswordEncoder passwordEncoder;

    public AuthenticationServiceImpl(
            MerchantRepository merchantRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder) {

        this.merchantRepository = merchantRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    // =========================================================
    // Helper Methods
    // =========================================================

    private Merchant findMerchantByEmailOrThrow(
            String email) {

        return merchantRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new MerchantNotFoundException(
                                "Merchant not found."));
    }

    private void validateMerchantStatus(
            Merchant merchant) {

        if (merchant.getStatus() != MerchantStatus.ACTIVE) {

            throw new AuthenticationFailedException(
                    "Merchant account is inactive.");
        }
    }

    private void validatePassword(
            String rawPassword,
            String encodedPassword) {

        if (!passwordEncoder.matches(
                rawPassword,
                encodedPassword)) {

            throw new AuthenticationFailedException(
                    "Invalid email or password.");
        }
    }

    // =========================================================
    // Merchant Login
    // =========================================================

    @Override
    public LoginResponse login(
            LoginRequest request) {

        Merchant merchant =
                findMerchantByEmailOrThrow(
                        request.getEmail());

        validateMerchantStatus(merchant);

        validatePassword(
                request.getPassword(),
                merchant.getPassword());

        String token =
                jwtService.generateToken(merchant);

        return new LoginResponse(

                token,

                "Bearer",

                merchant.getId(),

                merchant.getBusinessName(),

                merchant.getEmail()

        );
    }

}