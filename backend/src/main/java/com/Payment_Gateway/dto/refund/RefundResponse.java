package com.Payment_Gateway.dto.refund;

import java.math.BigDecimal;
import java.sql.Timestamp;

import com.Payment_Gateway.entity.enums.RefundStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundResponse {

    private Long id;

    private Long paymentId;

    private String refundReference;

    private BigDecimal amount;

    private RefundStatus status;

    private String reason;

    private Timestamp createdAt;
}