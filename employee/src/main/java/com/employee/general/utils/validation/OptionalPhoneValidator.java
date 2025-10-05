package com.employee.general.utils.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class OptionalPhoneValidator implements ConstraintValidator<OptionalPhone, String> {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+963[936485][0-9]{8}$");

    @Override
    public boolean isValid(String phone, ConstraintValidatorContext context) {
        if (phone == null || phone.trim().isEmpty()) {
            return true; // skip validation if blank
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }
}