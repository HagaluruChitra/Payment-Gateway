package com.Payment_Gateway.exception;

public class PaymentAlreadyCancelledException extends RuntimeException {

    public PaymentAlreadyCancelledException(String message) {
        super(message);
    }

}