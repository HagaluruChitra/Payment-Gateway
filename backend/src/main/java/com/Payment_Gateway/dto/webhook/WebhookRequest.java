package com.Payment_Gateway.dto.webhook;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebhookRequest {

    @NotNull(message = "Merchant ID is required")
    private Long merchantId;

    @NotBlank(message = "Payment reference is required")
    private String paymentReference;

    @NotBlank(message = "Event type is required")
    @Size(max = 100, message = "Event type cannot exceed 100 characters")
    private String eventType;

    @NotBlank(message = "Payload is required")
    private String payload;
}