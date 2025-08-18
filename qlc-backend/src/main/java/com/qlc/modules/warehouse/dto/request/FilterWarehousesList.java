package com.qlc.modules.warehouse.dto.request;

import com.qlc.general.utils.Filterable;
import com.qlc.modules.warehouse.model.Warehouse;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

@Data
public class FilterWarehousesList  implements Filterable<Warehouse> {

    @NotNull(message = "{field.is_required}")
    @Valid
    private FilterWarehousesList.Filter filter;

    @Getter
    @Setter
    private static class Filter {
        @NotNull(message = "{field.is_required}")
        private Long governorateId;
        private Long cityId;


    }

    @Override
    public Specification<Warehouse> toSpecification() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter != null) {
                if (filter.getCityId() != null) {
                    predicates.add(cb.equal(root.get("city").get("id"), filter.getCityId()));
                }
                if (filter.getGovernorateId() != null) {
                    predicates.add(cb.equal(root.get("governorate").get("id"), filter.getGovernorateId()));
                }
            }

            return predicates.isEmpty() ? null : cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}