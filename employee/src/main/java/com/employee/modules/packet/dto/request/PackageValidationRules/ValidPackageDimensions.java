package com.employee.modules.packet.dto.request.PackageValidationRules;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PackageDimensionsValidator.class)
@Documented
public @interface ValidPackageDimensions {
    String message() default "Invalid package dimensions";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}