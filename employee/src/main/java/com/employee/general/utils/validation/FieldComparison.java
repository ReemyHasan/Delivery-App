package com.employee.general.utils.validation;

import com.employee.general.enums.ComparisonType;
import com.employee.general.utils.validation.FieldComparisonValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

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