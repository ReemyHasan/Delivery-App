package com.qlc.modules.warehouse.service;

import com.qlc.general.enums.WarehouseStatus;
import com.qlc.general.utils.GenericSpecification;
import com.qlc.modules.warehouse.dto.request.FilterWarehousesList;
import com.qlc.modules.warehouse.dto.response.WarehouseClientDTO;
import com.qlc.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import com.qlc.modules.warehouse.mapper.WarehouseMapper;
import com.qlc.modules.warehouse.model.Warehouse;
import com.qlc.modules.warehouse.repository.CustomWarehouseRepository;
import com.qlc.modules.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final CustomWarehouseRepository customWarehouseRepository;
    private final WarehouseRepository warehouseRepository;

    public List<WarehouseClientDTO> getSuggestedWarehouses(FilterWarehousesList filters) {
        Specification<Warehouse> base = GenericSpecification.equalsIgnoreNull("status", WarehouseStatus.ACTIVE);

        Specification<Warehouse> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<Warehouse> spec = (extra != null) ? base.and(extra) : base;

        return customWarehouseRepository.findSummaries(spec);
    }


    public List<WarehouseEmployeeDTO> getEmployeeSuggestedWarehouses(FilterWarehousesList filters) {
        Specification<Warehouse> base = GenericSpecification.equalsIgnoreNull("status", WarehouseStatus.ACTIVE);

        Specification<Warehouse> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<Warehouse> spec = (extra != null) ? base.and(extra) : base;

        return warehouseRepository.findAll(spec).stream().map(WarehouseMapper::toEmployeeDTO).toList();
    }
}
