package com.qlc.general.utils.validation;

import com.qlc.general.enums.ComparisonType;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import javax.swing.*;
import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FieldComparisonValidator.class)
@Documented
public @interface FieldComparison {
    String message() default "{field_comparison_invalid}";
    String first();
    String second();
    ComparisonType comparison();
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}