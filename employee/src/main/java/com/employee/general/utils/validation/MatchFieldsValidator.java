package com.employee.general.utils.validation;

import com.employee.general.utils.validation.MatchFields;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanWrapperImpl;

public class MatchFieldsValidator implements ConstraintValidator<MatchFields, Object> {

    private final Logger log = LoggerFactory.getLogger(MatchFieldsValidator.class);

    private String firstField;
    private String secondField;
    private String message;

    @Override
    public void initialize(MatchFields constraintAnnotation) {
        this.firstField = constraintAnnotation.first();
        this.secondField = constraintAnnotation.second();
        this.message = constraintAnnotation.message();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        Object first = new BeanWrapperImpl(value).getPropertyValue(firstField);
        Object second = new BeanWrapperImpl(value).getPropertyValue(secondField);

        boolean valid = (first == null && second == null) || (first != null && first.equals(second));

        if (!valid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(secondField)
                    .addConstraintViolation();
        }

        return valid;
    }
}