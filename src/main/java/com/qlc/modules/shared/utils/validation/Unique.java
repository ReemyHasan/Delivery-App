package com.qlc.modules.shared.utils.validation;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = UniqueValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Unique {

    String message() default "{unique.field}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * Entity class where the uniqueness should be checked.
     */
    Class<?> entity();

    /**
     * The field name in the entity to check for uniqueness.
     */
    String fieldName();

    String idField() default "id";
    String exclude() default "";
}
