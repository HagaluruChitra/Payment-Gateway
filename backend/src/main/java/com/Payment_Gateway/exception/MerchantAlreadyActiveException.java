package com.Payment_Gateway.exception;

public class MerchantAlreadyActiveException extends RuntimeException {

    public MerchantAlreadyActiveException(String message) {
        super(message);
    }

}