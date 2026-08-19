package com.Payment_Gateway.exception;

public class MerchantAlreadyInactiveException extends RuntimeException {

    public MerchantAlreadyInactiveException(String message) {
        super(message);
    }

}