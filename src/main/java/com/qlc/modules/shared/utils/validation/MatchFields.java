package com.qlc.modules.shared.utils.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = MatchFieldsValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface MatchFields {

    String message() default "{fields.mismatch}";
    String first();  // e.g., "password"
    String second(); // e.g., "passwordConfirmation"

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

}
