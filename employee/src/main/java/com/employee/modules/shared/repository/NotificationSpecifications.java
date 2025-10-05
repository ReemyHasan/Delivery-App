package com.employee.modules.shared.repository;

import com.employee.modules.shared.model.Notification;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class NotificationSpecifications {

    public static Specification<Notification> belongsToActor(Long actorId, String actorType) {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("actorId"), actorId),
                cb.equal(root.get("actorType"), actorType)
        );
    }

    public static Specification<Notification> isToday() {
        return (root, query, cb) -> {
            Expression<LocalDate> date = cb.function("DATE", LocalDate.class, root.get("createdAt"));
            return cb.equal(date, LocalDate.now());
        };
    }

    public static Specification<Notification> isYesterday() {
        return (root, query, cb) -> {
            Expression<LocalDate> date = cb.function("DATE", LocalDate.class, root.get("createdAt"));
            return cb.equal(date, LocalDate.now().minusDays(1));
        };
    }

    public static Specification<Notification> isEarlier() {
        return (root, query, cb) -> {
            Expression<LocalDate> date = cb.function("DATE", LocalDate.class, root.get("createdAt"));
            return cb.lessThan(date, LocalDate.now().minusDays(1));
        };
    }
}
