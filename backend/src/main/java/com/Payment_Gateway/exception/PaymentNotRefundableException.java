package com.Payment_Gateway.exception;

public class PaymentNotRefundableException extends RuntimeException {

    public PaymentNotRefundableException(String message) {
        super(message);
    }
}