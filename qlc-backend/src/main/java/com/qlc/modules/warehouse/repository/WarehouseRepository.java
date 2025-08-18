package com.qlc.modules.warehouse.repository;

import com.qlc.modules.warehouse.dto.response.WarehouseClientDTO;
import com.qlc.modules.warehouse.model.Warehouse;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    List<Warehouse> findAll(Specification<Warehouse> spec);

}
