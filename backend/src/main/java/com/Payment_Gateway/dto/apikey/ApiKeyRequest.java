package com.Payment_Gateway.dto.apikey;

import com.Payment_Gateway.entity.enums.Environment;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiKeyRequest {

    @NotNull(message = "Environment is required")
    private Environment environment;
}