package com.Payment_Gateway.exception;

public class ApiKeyAlreadyActiveException extends RuntimeException {

    public ApiKeyAlreadyActiveException(String message) {
        super(message);
    }

}