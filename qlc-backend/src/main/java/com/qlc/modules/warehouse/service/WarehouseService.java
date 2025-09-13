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
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class WarehouseService {

    private final CustomWarehouseRepository customWarehouseRepository;
    private final WarehouseRepository warehouseRepository;

    public WarehouseService(CustomWarehouseRepository customWarehouseRepository, WarehouseRepository warehouseRepository) {
        this.customWarehouseRepository = customWarehouseRepository;
        this.warehouseRepository = warehouseRepository;
    }
//    private final RedisCacheService redisCacheService;
//
//    private static final String WAREHOUSE_LIST_KEY = "warehouses:all";
//    private static final String WAREHOUSE_KEY_PREFIX = "warehouse:"; // warehouse:123
//    private static final int SAVED_DATA_IN_MINUTES = 60;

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

    public Warehouse validateWarehouseBelongsToLocation(Long warehouseId, Long cityId, Long governorateId) {
        Optional<Warehouse> warehouseOpt = Optional.empty();

        if (cityId != null) {
            warehouseOpt = warehouseRepository.findByIdAndCityId(warehouseId, cityId);
        }

        if (warehouseOpt.isEmpty() && governorateId != null) {
            warehouseOpt = warehouseRepository.findByIdAndGovernorateId(warehouseId, governorateId);
        }

        return warehouseOpt.orElseThrow(() -> new EntityNotFoundException(
                getMessage("warehouse_not_exist_or_not_belong_to_city_or_governorate")
        ));
    }

}
