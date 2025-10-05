package com.employee.general.utils.validation;

import com.employee.general.enums.ComparisonType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapperImpl;

public class FieldComparisonValidator implements ConstraintValidator<FieldComparison, Object> {


    private String firstField;
    private String secondField;
    private ComparisonType comparison;

    @Override
    public void initialize(FieldComparison constraintAnnotation) {
        this.firstField = constraintAnnotation.first();
        this.secondField = constraintAnnotation.second();
        this.comparison = constraintAnnotation.comparison();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        try {
            Object first = new BeanWrapperImpl(value).getPropertyValue(firstField);
            Object second = new BeanWrapperImpl(value).getPropertyValue(secondField);

            if (!(first instanceof Number) || !(second instanceof Number)) {
                return true; // ignore if not numbers
            }

            double firstVal = ((Number) first).doubleValue();
            double secondVal = ((Number) second).doubleValue();

            return switch (comparison) {
                case ComparisonType.GREATER_THAN -> firstVal > secondVal;
                case ComparisonType.GREATER_THAN_OR_EQUAL -> firstVal >= secondVal;
                case ComparisonType.LESS_THAN -> firstVal < secondVal;
                case ComparisonType.LESS_THAN_OR_EQUAL -> firstVal <= secondVal;
            };

        } catch (Exception e) {
            return true;
        }
    }
}