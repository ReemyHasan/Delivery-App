package com.qlc.general.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidationErrorResponse {
    private boolean success = false;
    private String message = "Validation failed";
    private Map<String, String> errors;

    public static ValidationErrorResponse of(String message, Map<String, String> errors) {
        return new ValidationErrorResponse(false, message, errors);
    }
}