package com.employee.general.utils.validation;

import com.employee.general.utils.validation.OptionalPhoneValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = OptionalPhoneValidator.class)
@Documented
public @interface OptionalPhone {
    String message() default "{pattern.phone_number}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}