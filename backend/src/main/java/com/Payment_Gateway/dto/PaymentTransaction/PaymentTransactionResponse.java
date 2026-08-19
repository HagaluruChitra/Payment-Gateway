package com.Payment_Gateway.dto.PaymentTransaction;

import java.math.BigDecimal;
import java.sql.Timestamp;

import com.Payment_Gateway.entity.enums.PaymentMethod;
import com.Payment_Gateway.entity.enums.TransactionStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTransactionResponse {

    private Long id;

    private Long paymentId;

    private String gatewayTransactionId;

    private PaymentMethod paymentMethod;

    private BigDecimal amount;

    private TransactionStatus status;

    private String gatewayResponse;

    private Timestamp createdAt;
}