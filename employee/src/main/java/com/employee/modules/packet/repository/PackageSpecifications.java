package com.employee.modules.packet.repository;

import com.employee.modules.packet.model.PackageEntity;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class PackageSpecifications {

    public static Specification<PackageEntity> hasSenderMobile(String mobile) {
        return (root, query, criteriaBuilder)
                -> criteriaBuilder.equal(root.get("senderMobile"), mobile);
    }

    public static Specification<PackageEntity> hasReceiverMobile(String mobile) {
        return (root, query, criteriaBuilder)
                -> criteriaBuilder.equal(root.get("receiverMobile"), mobile);
    }

    public static Specification<PackageEntity> trackingNumberContains(String search) {
        return (root, query, criteriaBuilder)
                ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get("trackingNumber")), "%" + search.toLowerCase() + "%");
    }


    public static Specification<PackageEntity> dateBetween(LocalDate start, LocalDate end) {
        return (root, query, criteriaBuilder) -> {
            if (start != null && end != null) {
                return criteriaBuilder.between(root.get("createdAt"), start.atStartOfDay(), end.atTime(23, 59, 59));
            } else if (start != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), start.atStartOfDay());
            } else if (end != null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), end.atTime(23, 59, 59));
            }
            return criteriaBuilder.conjunction();
        };
    }

    public static Specification<PackageEntity> search(String keyword) {
        return (root, query, criteriaBuilder) -> {

            Expression<String> trackingNumberLowercase = criteriaBuilder.lower(root.get("trackingNumber"));
            Expression<String> senderMobileLowercase = criteriaBuilder.lower(root.get("senderMobile"));
            Expression<String> receiverMobileLowercase = criteriaBuilder.lower(root.get("receiverMobile"));

            return criteriaBuilder.or(
                    criteriaBuilder.like(trackingNumberLowercase, "%" + keyword.toLowerCase() + "%"),
                    criteriaBuilder.like(senderMobileLowercase, "%" + keyword.toLowerCase() + "%"),
                    criteriaBuilder.like(receiverMobileLowercase, "%" + keyword.toLowerCase() + "%")

            );
        };
    }
}