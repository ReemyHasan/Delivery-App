package com.qlc.modules.warehouse.repository;

import com.qlc.modules.warehouse.dto.response.WarehouseClientDTO;
import com.qlc.modules.warehouse.model.Warehouse;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    List<Warehouse> findAll(Specification<Warehouse> spec);
    Optional<Warehouse> findByIdAndCityId(Long id, Long cityId);
    Optional<Warehouse> findByIdAndGovernorateId(Long id, Long governorateId);

//    @Query("SELECT w FROM Warehouse w LEFT JOIN FETCH w.mainWarehouse")
//    List<Warehouse> findAllWithMainWarehouse(Specification<Warehouse> spec);

}
