package com.Payment_Gateway.exception;

public class DuplicateGatewayTransactionException extends RuntimeException {

    public DuplicateGatewayTransactionException(String message) {
        super(message);
    }
}