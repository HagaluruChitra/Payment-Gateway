package com.Payment_Gateway.dto.payment;

import java.math.BigDecimal;
import java.sql.Timestamp;

import com.Payment_Gateway.entity.enums.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long id;

    private String paymentId;

    private Long merchantId;

    private BigDecimal amount;

    private String currency;

    private String customerName;

    private String customerEmail;

    private String customerPhone;

    private String description;

    private PaymentStatus status;

    private Timestamp createdAt;
}