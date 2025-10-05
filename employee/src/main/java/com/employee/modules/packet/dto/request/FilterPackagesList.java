package com.employee.modules.packet.dto.request;

import com.employee.general.enums.DeliveryStatus;
import com.employee.general.exception.CustomException;
import com.employee.general.utils.Filterable;
import com.employee.modules.packet.model.PackageEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import static com.employee.general.utils.PublicFunctions.getMessage;


public class FilterPackagesList implements Filterable<PackageEntity> {

    private String dateRange;
    private String deliveryStatus;
    private String search;

    public String getDateRange() {
        return dateRange;
    }

    public void setDateRange(String dateRange) {
        this.dateRange = dateRange;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public enum DateRange {
        TODAY,
        THIS_WEEK,
        THIS_MONTH,
        THIS_YEAR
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
                    cb.like(cb.lower(root.get("receiverMobile")), like),
                    cb.like(cb.lower(root.get("name")), like)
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

    private void addDateRangePredicate(Root<PackageEntity> root, CriteriaBuilder cb, List<Predicate> predicates) {
        if (dateRange == null || dateRange.isBlank()) return;

        LocalDateTime start = null;
        LocalDateTime end = null;

        try {
            DateRange range = DateRange.valueOf(dateRange.trim().toUpperCase());
            switch (range) {
                case TODAY -> {
                    start = LocalDate.now().atStartOfDay();
                    end = LocalDate.now().atTime(23, 59, 59);
                }
                case THIS_WEEK -> {
                    LocalDate today = LocalDate.now();
                    start = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY)).atStartOfDay();
                    end = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY)).atTime(23, 59, 59);
                }
                case THIS_MONTH -> {
                    LocalDate firstDay = LocalDate.now().withDayOfMonth(1);
                    LocalDate lastDay = LocalDate.now().withDayOfMonth(firstDay.lengthOfMonth());
                    start = firstDay.atStartOfDay();
                    end = lastDay.atTime(23, 59, 59);
                }
                case THIS_YEAR -> {
                    LocalDate firstDay = LocalDate.of(LocalDate.now().getYear(), 1, 1);
                    LocalDate lastDay = LocalDate.of(LocalDate.now().getYear(), 12, 31);
                    start = firstDay.atStartOfDay();
                    end = lastDay.atTime(23, 59, 59);
                }
            }
        } catch (IllegalArgumentException e) {
            return;
        }
        if (start != null && end != null) {
            predicates.add(cb.between(root.get("createdAt"), start, end));
        }
    }
}