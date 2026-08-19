package com.Payment_Gateway.exception;

public class InvalidRefundAmountException extends RuntimeException {

    public InvalidRefundAmountException(String message) {
        super(message);
    }
}