package com.Payment_Gateway.exception;

public class DuplicateBusinessNameException extends RuntimeException {

    public DuplicateBusinessNameException(String message) {
        super(message);
    }

}