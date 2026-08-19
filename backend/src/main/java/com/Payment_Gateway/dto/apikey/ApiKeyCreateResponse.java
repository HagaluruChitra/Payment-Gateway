package com.Payment_Gateway.dto.apikey;

import java.sql.Timestamp;

import com.Payment_Gateway.entity.enums.ApiKeyStatus;
import com.Payment_Gateway.entity.enums.Environment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiKeyCreateResponse {

    private Long id;

    private Long merchantId;

    private String publicKey;

    private String secretKey;

    private Environment environment;

    private ApiKeyStatus status;

    private Timestamp createdAt;
}