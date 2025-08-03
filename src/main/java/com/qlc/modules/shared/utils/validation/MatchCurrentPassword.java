package com.qlc.modules.shared.utils.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = MatchCurrentPasswordValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface MatchCurrentPassword {

    String message() default "{password.incorrect}";
    String field();
    String table();

    String passwordField() default "password";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
