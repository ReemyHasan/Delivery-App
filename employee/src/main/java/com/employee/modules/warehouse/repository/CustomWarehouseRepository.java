package com.employee.modules.warehouse.repository;

import com.employee.modules.shared.dto.response.CityDTO;
import com.employee.modules.shared.dto.response.GovernorateDTO;
import com.employee.modules.shared.model.City;
import com.employee.modules.shared.model.Governorate;
import com.employee.modules.warehouse.dto.response.WarehouseClientDTO;
import com.employee.modules.warehouse.model.Warehouse;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CustomWarehouseRepository {


    @PersistenceContext
    private EntityManager em;

    public List<WarehouseClientDTO> findSummaries(@Nullable Specification<Warehouse> spec) {
        CriteriaBuilder cb = em.getCriteriaBuilder();

        CriteriaQuery<WarehouseClientDTO> cq = cb.createQuery(WarehouseClientDTO.class);
        Root<Warehouse> root = cq.from(Warehouse.class);

        Join<Warehouse, Governorate> governorate = root.join("governorate", JoinType.LEFT);
        Join<Warehouse, City> city = root.join("city", JoinType.LEFT);

        cq.select(cb.construct(
                WarehouseClientDTO.class,
                root.get("id"),
                root.get("name"),
                root.get("code"),
                root.get("latitude"),
                root.get("longitude"),
                root.get("address"),

                cb.construct(GovernorateDTO.class,
                        governorate.get("id"),

                        governorate.get("nameEn"),
                        governorate.get("nameAr")),
                cb.construct(CityDTO.class,
                        city.get("id"),
                        city.get("nameEn"),
                        city.get("nameAr"))
        ));

        Predicate predicate = null;
        if (spec != null) {
            predicate = spec.toPredicate(root, cq, cb);
        }
        if (predicate != null) {
            cq.where(predicate);
        }

        cq.orderBy(cb.asc(root.get("name")));

        return em.createQuery(cq).getResultList();
    }


}
