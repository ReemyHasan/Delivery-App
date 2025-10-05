package com.employee.modules.packet.dto.request;

import com.employee.general.enums.DeliveryStatus;
import com.employee.general.exception.CustomException;
import com.employee.general.utils.Filterable;
import com.employee.modules.packet.model.PackageEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.employee.general.utils.PublicFunctions.getMessage;

public class EmployeeFilterPackagesList implements Filterable<PackageEntity> {
    private String search;
    private String deliveryStatus;

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    @Override
    public Specification<PackageEntity> toSpecification() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            addSearchPredicate(root, cb, predicates);
            addDeliveryStatusPredicate(root, cb, predicates);
            addDateRangePredicate(root, cb, predicates);

            return predicates.isEmpty() ? null : cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void addSearchPredicate(Root<PackageEntity> root, CriteriaBuilder cb, List<Predicate> predicates) {
        if (search != null && !search.isBlank()) {

            String like = "%" + search.toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("trackingNumber")), like),
                    cb.like(cb.lower(root.get("senderMobile")), like),
                    cb.like(cb.lower(root.get("receiverMobile")), like)
            ));
        }
    }
    private void addDeliveryStatusPredicate(Root<PackageEntity> root, CriteriaBuilder cb, List<Predicate> predicates) {
        if (deliveryStatus != null && !deliveryStatus.isBlank()) {
            try {
                DeliveryStatus status = DeliveryStatus.valueOf(deliveryStatus.trim().toUpperCase());
                predicates.add(cb.equal(root.get("deliveryStatus"), status));
            } catch (IllegalArgumentException e) {
                throw new CustomException(getMessage("enum.invalid"));
            }
        }
    }
    private void addDateRangePredicate(Root<PackageEntity> root, CriteriaBuilder cb, List<Predicate> predicates){
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(23, 59, 59);
        predicates.add(cb.between(root.get("createdAt"), start, end));

    }

}
