package com.qlc.modules.packet.dto.request.PackageValidationRules;

import com.qlc.general.enums.DeliveryType;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CoordinatesRequiredForDeliveryTypeValidator.class)
public @interface CoordinatesRequired {
    String message() default "Coordinates are required for this delivery type";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}