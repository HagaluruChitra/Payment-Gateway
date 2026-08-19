package com.Payment_Gateway.exception;

public class MerchantInactiveException extends RuntimeException {

    public MerchantInactiveException(String message) {
        super(message);
    }

}