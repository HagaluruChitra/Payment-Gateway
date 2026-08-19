package com.Payment_Gateway.exception;

public class DuplicatePaymentReferenceException extends RuntimeException {

    public DuplicatePaymentReferenceException(String message) {
        super(message);
    }

}