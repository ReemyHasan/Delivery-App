package com.qlc.modules.client.dto.request;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UpdateProfileValidator.class)
@Documented
public @interface ValidateUpdateProfile {
    String message() default "{invalid_profile_update_data}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}