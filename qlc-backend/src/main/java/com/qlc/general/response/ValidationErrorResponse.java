package com.qlc.general.response;


import java.util.Map;

public class ValidationErrorResponse {
    private boolean success = false;
    private String message = "Validation failed";
    private Map<String, String> errors;

    public static ValidationErrorResponse of(String message, Map<String, String> errors) {
        return new ValidationErrorResponse(false, message, errors);
    }

    public ValidationErrorResponse() {
    }

    public ValidationErrorResponse(boolean success, String message, Map<String, String> errors) {
        this.success = success;
        this.message = message;
        this.errors = errors;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }
}