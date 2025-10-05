package com.employee.general.exception;

public class CustomException extends RuntimeException {
    public CustomException(String message) {
        super(message);
    }
}