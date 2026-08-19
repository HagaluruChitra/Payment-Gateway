package com.Payment_Gateway.exception;

public class InvalidRefundStatusException extends RuntimeException {

    public InvalidRefundStatusException(String message) {
        super(message);
    }
}