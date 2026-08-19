package com.Payment_Gateway.exception;

public class DuplicateOrderIdException extends RuntimeException {

    public DuplicateOrderIdException(String message) {
        super(message);
    }

}