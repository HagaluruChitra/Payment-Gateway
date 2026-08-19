package com.Payment_Gateway.exception;

public class InvalidTransactionStatusException extends RuntimeException {

    public InvalidTransactionStatusException(String message) {
        super(message);
    }
}