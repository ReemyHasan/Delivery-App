package com.employee.modules.warehouse.dto.request;

import com.employee.general.utils.Filterable;
import com.employee.modules.warehouse.model.Warehouse;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class FilterWarehousesList  implements Filterable<Warehouse> {

    @NotNull(message = "{field.is_required}")
    private Long governorateId;
    private Long cityId;


    public FilterWarehousesList(Long governorateId, Long cityId) {
        this.governorateId = governorateId;
        this.cityId = cityId;
    }
    public FilterWarehousesList(Long governorateId) {
        this.governorateId = governorateId;
    }

    public FilterWarehousesList() {

    }

    public Long getGovernorateId() {
        return governorateId;
    }

    public void setGovernorateId(Long governorateId) {
        this.governorateId = governorateId;
    }

    public Long getCityId() {
        return cityId;
    }

    public void setCityId(Long cityId) {
        this.cityId = cityId;
    }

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