package com.employee.modules.packet.dto.request.PackageValidationRules;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PackageCreationValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPackageDetails {
    String message() default "Invalid package request";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
