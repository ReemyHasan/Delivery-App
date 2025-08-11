package com.qlc.modules.packet.dto.request;

import com.qlc.general.utils.Filterable;
import com.qlc.general.utils.GenericSpecification;
import com.qlc.modules.packet.model.PackageEntity;
import jakarta.persistence.criteria.Predicate;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Data
public class FilterPackagesList implements Filterable<PackageEntity> {

    private Filter filter;

    @Getter
    @Setter
    private static class Filter {
        private LocalDate dateBefore;
        private LocalDate dateAfter;

        private String search;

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

                if (filter.getDateBefore() != null || filter.getDateAfter() != null) {
                    if (filter.getDateBefore() != null && filter.getDateAfter() != null) {
                        predicates.add(cb.between(
                                root.get("createdAt"),
                                filter.getDateAfter().atStartOfDay(),
                                filter.getDateBefore().atTime(23, 59, 59)
                        ));
                    } else if (filter.getDateBefore() != null) {
                        predicates.add(cb.lessThanOrEqualTo(
                                root.get("createdAt"),
                                filter.getDateBefore().atTime(23, 59, 59)
                        ));
                    } else {
                        predicates.add(cb.greaterThanOrEqualTo(
                                root.get("createdAt"),
                                filter.getDateAfter().atStartOfDay()
                        ));
                    }
                }
            }

            return predicates.isEmpty() ? null : cb.and(predicates.toArray(new Predicate[0]));
        };
    }
//        List<Specification<PackageEntity>> specs = new ArrayList<>();

//        if (filter != null) {
//            // Search in multiple fields
//            if (filter.getSearch() != null && !filter.getSearch().isBlank()) {
//                String like = filter.getSearch().toLowerCase();
//                specs.add(
//                        GenericSpecification.<PackageEntity>containsIgnoreNull("trackingNumber", like)
//                                .or(GenericSpecification.<PackageEntity>containsIgnoreNull("senderMobile", like))
//                                .or(GenericSpecification.<PackageEntity>containsIgnoreNull("receiverMobile", like))
//                );
//            }
//
//            // Date range
//            if (filter.getDateBefore() != null || filter.getDateAfter() != null) {
//                LocalDate start = filter.getDateAfter();
//                LocalDate end = filter.getDateBefore();
//                specs.add(GenericSpecification.dateBetween("createdAt", start, end));
//            }
//        }
//
//        return Specification.allOf(specs);

}