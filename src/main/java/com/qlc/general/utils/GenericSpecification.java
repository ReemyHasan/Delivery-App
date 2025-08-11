package com.qlc.general.utils;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class GenericSpecification {

    private static <T> Path<?> getPath(Root<T> root, String field) {
        if (field.contains(".")) {
            String[] parts = field.split("\\.");
            Path<?> path = root;
            for (String part : parts) {
                path = path.get(part);
            }
            return path;
        } else {
            return root.get(field);
        }
    }

    public static <T> Specification<T> equalsIgnoreNull(String field, Object value) {
        return (root, query, cb) ->
                value == null ? null : cb.equal(getPath(root, field), value);
    }


    public static <T> Specification<T> greaterThanIgnoreNull(String field, Number value) {
        return (root, query, cb) ->
                value == null ? null : cb.gt(getPath(root, field).as(Number.class), value);
    }

    public static <T> Specification<T> containsIgnoreNull(String field, String value) {
        return (root, query, cb) ->
                value == null ? null : cb.like(cb.lower(getPath(root, field).as(String.class)),
                        "%" + value.toLowerCase() + "%");
    }


    public static <T> Specification<T> dateBetween(String field, LocalDate start, LocalDate end) {
        return (root, query, cb) -> {
            var datePath = getPath(root, field).as(LocalDate.class);
            if (start != null && end != null) {
                return cb.between(datePath, start, end);
            } else if (start != null) {
                return cb.greaterThanOrEqualTo(datePath, start);
            } else if (end != null) {
                return cb.lessThanOrEqualTo(datePath, end);
            }
            return null;
        };
    }

    public static <T> Specification<T> dateBefore(String field, LocalDate date) {
        return (root, query, cb) ->
                date == null ? null : cb.lessThan(getPath(root, field).as(LocalDate.class), date);
    }

    public static <T> Specification<T> dateAfter(String field, LocalDate date) {
        return (root, query, cb) ->
                date == null ? null : cb.greaterThan(getPath(root, field).as(LocalDate.class), date);
    }

    public static <T> Specification<T> dateTimeBetween(String field, LocalDateTime start, LocalDateTime end) {
        return (root, query, cb) -> {
            var path = getPath(root, field).as(LocalDateTime.class);
            if (start != null && end != null) {
                return cb.between(path, start, end);
            } else if (start != null) {
                return cb.greaterThanOrEqualTo(path, start);
            } else if (end != null) {
                return cb.lessThanOrEqualTo(path, end);
            }
            return null;
        };
    }
}