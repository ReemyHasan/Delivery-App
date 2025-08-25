package com.qlc.modules.packet.dto.request;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.qlc.general.enums.DeliveryStatus;
import com.qlc.general.exception.CustomException;
import com.qlc.general.utils.Filterable;
import com.qlc.general.utils.GenericSpecification;
import com.qlc.modules.packet.model.PackageEntity;
import jakarta.persistence.criteria.Predicate;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import static com.qlc.general.utils.PublicFunctions.getMessage;


@Data
public class FilterPackagesList implements Filterable<PackageEntity> {

    private Filter filter;

    @Getter
    @Setter
    private static class Filter {
        private String dateRange;
        private String deliveryStatus;

        private String search;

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

            if (filter != null) {
                if (filter.getSearch() != null && !filter.getSearch().isBlank()) {
                    String like = "%" + filter.getSearch().toLowerCase() + "%";
                    predicates.add(cb.or(
                            cb.like(cb.lower(root.get("trackingNumber")), like),
                            cb.like(cb.lower(root.get("senderMobile")), like),
                            cb.like(cb.lower(root.get("receiverMobile")), like)
                    ));
                }

                if (filter.getDeliveryStatus() != null) {
                    try {
                        DeliveryStatus status = DeliveryStatus.valueOf(
                                filter.getDeliveryStatus().trim().toUpperCase()
                        );
                        predicates.add(cb.equal(root.get("deliveryStatus"), status));
                    } catch (IllegalArgumentException e) {
                        throw new CustomException(getMessage("enum.invalid"));
                    }
                }

                if (filter.getDateRange() != null) {
                    LocalDateTime start = null;
                    LocalDateTime end = null;

                    try {
                        DateRange range = DateRange.valueOf(
                                filter.getDateRange().trim().toUpperCase()
                        );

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
                        throw new CustomException(getMessage("enum.invalid"));
                    }
                    if (start != null && end != null) {
                        predicates.add(cb.between(root.get("createdAt"), start, end));
                    }
                }

            }

            return predicates.isEmpty() ? null : cb.and(predicates.toArray(new Predicate[0]));
        };
    }

}