package com.qlc.general.utils.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

import static com.qlc.general.constants.Constants.MAX_FILE_SIZE_BYTES;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FileValidator.class)
@Documented
public @interface FileConstraint {
    String message() default "{file.invalid}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    String[] allowedTypes() default {
            "image/jpeg", "image/png", "image/jpg", "image/webp"
    };

    long maxSize() default MAX_FILE_SIZE_BYTES;
}