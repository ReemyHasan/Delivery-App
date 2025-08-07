package com.qlc.modules.shared.utils.validation;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class UniqueValidator implements ConstraintValidator<Unique, Object> {


    private Class<?> entityClass;
    private String fieldName;
    private String idField;
    private String excludeValue;
    private String message;

    @PersistenceContext
    private EntityManager entityManager;
    private boolean hasDeletedAt;


    @Override
    public void initialize(Unique constraintAnnotation) {
        this.entityClass = constraintAnnotation.entity();
        this.fieldName = constraintAnnotation.fieldName();
        this.idField = constraintAnnotation.idField();
        this.excludeValue = constraintAnnotation.exclude();
        this.message = constraintAnnotation.message();

        try {
            entityClass.getDeclaredField("deletedAt");
            hasDeletedAt = true;
        } catch (NoSuchFieldException e) {
            hasDeletedAt = false;
        }

    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true;


        StringBuilder jpql = new StringBuilder("SELECT COUNT(e) FROM " + entityClass.getName() + " e WHERE e." + fieldName + " = :value");

        if (!excludeValue.isEmpty()) {
            jpql.append(" AND e.").append(idField).append(" != :excludeValue");
        }

        if (hasDeletedAt) {
            jpql.append(" AND e.deletedAt IS NULL");
        }
        Query query = entityManager.createQuery(jpql.toString());
        query.setParameter("value", value);
        if (!excludeValue.isEmpty()) {
            query.setParameter("excludeValue", excludeValue);
        }

        Long count = (Long) query.getSingleResult();

        if (count == 0) return true;

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
        return false;
    }

}
