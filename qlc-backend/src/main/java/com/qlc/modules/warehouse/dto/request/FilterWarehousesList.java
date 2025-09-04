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
    private Long governorateId;
    private Long cityId;


    @Override
    public Specification<Warehouse> toSpecification() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (cityId != null) {
                predicates.add(cb.equal(root.get("city").get("id"), cityId));
            }
            if (governorateId != null) {
                predicates.add(cb.equal(root.get("governorate").get("id"), governorateId));
            }


            return predicates.isEmpty() ? null : cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}