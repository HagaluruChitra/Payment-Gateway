package com.Payment_Gateway.dto.webhook;

import java.sql.Timestamp;

import com.Payment_Gateway.entity.enums.WebhookStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebhookResponse {

    private Long id;

    private Long merchantId;

    private Long paymentId;

    private String eventType;

    private String payload;

    private WebhookStatus status;

    private Timestamp createdAt;
}