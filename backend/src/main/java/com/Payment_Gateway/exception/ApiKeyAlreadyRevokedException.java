package com.Payment_Gateway.exception;

public class ApiKeyAlreadyRevokedException extends RuntimeException {

    public ApiKeyAlreadyRevokedException(String message) {
        super(message);
    }

}