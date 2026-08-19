package com.Payment_Gateway.service;

import com.Payment_Gateway.dto.auth.LoginRequest;
import com.Payment_Gateway.dto.auth.LoginResponse;

public interface AuthenticationService {

    // ============================================
    // Merchant Login
    // ============================================

    LoginResponse login(LoginRequest request);

}