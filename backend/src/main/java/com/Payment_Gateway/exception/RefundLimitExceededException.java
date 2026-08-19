package com.Payment_Gateway.exception;

public class RefundLimitExceededException extends RuntimeException {

    public RefundLimitExceededException(String message) {
        super(message);
    }
}