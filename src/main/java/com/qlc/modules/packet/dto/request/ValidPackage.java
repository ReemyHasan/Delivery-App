package com.qlc.modules.packet.dto.request;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = CreatePackageValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPackage {
    String message() default "Invalid package request";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
