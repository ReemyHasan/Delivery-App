package com.employee.modules.warehouse.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.employee.general.enums.WarehouseStatus;
import com.employee.general.enums.WarehouseType;
import com.employee.general.utils.GenericSpecification;
import com.employee.infrastructure.service.RedisCacheService;
import com.employee.modules.warehouse.dto.request.FilterWarehousesList;
import com.employee.modules.warehouse.dto.response.WarehouseClientDTO;
import com.employee.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import com.employee.modules.warehouse.mapper.WarehouseMapper;
import com.employee.modules.warehouse.model.Warehouse;
import com.employee.modules.warehouse.repository.CustomWarehouseRepository;
import com.employee.modules.warehouse.repository.WarehouseRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Service
public class WarehouseService {

    private final CustomWarehouseRepository customWarehouseRepository;
    private final WarehouseRepository warehouseRepository;
    private final RedisCacheService redisCacheService;

    public WarehouseService(CustomWarehouseRepository customWarehouseRepository, WarehouseRepository warehouseRepository, RedisCacheService redisCacheService) {
        this.customWarehouseRepository = customWarehouseRepository;
        this.warehouseRepository = warehouseRepository;
        this.redisCacheService = redisCacheService;
    }
//
    private static final String WAREHOUSE_LIST_KEY = "warehouses:";
//    private static final String WAREHOUSE_KEY_PREFIX = "warehouse:"; // warehouse:123
    private static final int SAVED_DATA_IN_MINUTES = 60;
    private static final String ALLOWED_WAREHOUSES_KEY = "allowed_warehouses:";
    public List<WarehouseClientDTO> getSuggestedWarehouses(FilterWarehousesList filters) {
        String cacheKey = WAREHOUSE_LIST_KEY;
        if (filters != null && filters.getGovernorateId() != null) {
            cacheKey += ":gov:" + filters.getGovernorateId();
            if(filters.getCityId()!=null){
                cacheKey += ":city:" + filters.getCityId();
            }
        }

        List<WarehouseClientDTO> cached = redisCacheService.get(cacheKey, new TypeReference<>() {});
        if (cached != null) {
            return cached;
        }

        Specification<Warehouse> base = GenericSpecification.equalsIgnoreNull("status", WarehouseStatus.ACTIVE);

        Specification<Warehouse> packetShopSpec = GenericSpecification.equalsIgnoreNull("type", WarehouseType.PACKET_SHOP);
        base = base.and(packetShopSpec);

        Specification<Warehouse> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<Warehouse> spec = (extra != null) ? base.and(extra) : base;
        List<WarehouseClientDTO> results = customWarehouseRepository.findSummaries(spec);
        redisCacheService.put(cacheKey, results, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));

        return results;
    }


    public List<WarehouseEmployeeDTO> getAllWarehouses(FilterWarehousesList filters) {
        String cacheKey = WAREHOUSE_LIST_KEY+":all";
        if (filters != null && filters.getGovernorateId() != null) {
            cacheKey += ":gov:" + filters.getGovernorateId();
            if(filters.getCityId()!=null){
                cacheKey += ":city:" + filters.getCityId();
            }
        }
        List<WarehouseEmployeeDTO> cached = redisCacheService.get(cacheKey, new TypeReference<>() {});
        if (cached != null) {
            return cached;
        }

        Specification<Warehouse> base = GenericSpecification.equalsIgnoreNull("status", WarehouseStatus.ACTIVE);

        Specification<Warehouse> extra = null;
        if (filters != null) {
            extra = filters.toSpecification();
        }

        Specification<Warehouse> spec = (extra != null) ? base.and(extra) : base;
        List<WarehouseEmployeeDTO> results =  warehouseRepository.findAll(spec).stream().map(WarehouseMapper::toEmployeeDTO).toList();
        redisCacheService.put(cacheKey, results, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));

        return results;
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

    public Warehouse findWithEmployees(Long warehouseId) {
        Optional<Warehouse> warehouseOpt = warehouseRepository.findWithEmployees(warehouseId);

        return warehouseOpt.orElseThrow(() -> new EntityNotFoundException(
                getMessage("warehouse_not_exist")
        ));
    }


    public List<WarehouseEmployeeDTO> getAllowedWarehousesForShipment(Long warehouseId) {
        String cacheKey = ALLOWED_WAREHOUSES_KEY + warehouseId;

        List<WarehouseEmployeeDTO> cached = redisCacheService.get(cacheKey, new TypeReference<>() {});
        if (cached != null) {
            return cached;
        }

        Warehouse source = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("warehouse_not_exist")));

        List<Warehouse> allowed = new ArrayList<>();

        if (source.getMainWarehouse() != null && !source.getMainWarehouse().getId().equals(source.getId())) {
            allowed.add(source.getMainWarehouse());
        }

        List<Warehouse> hubs = warehouseRepository.findByGovernorateIdAndType(
                source.getGovernorate().getId(),
                WarehouseType.GOVERNORATE_HUB
        );
        allowed.addAll(hubs);

        List<WarehouseEmployeeDTO> result = allowed.stream()
                .map(WarehouseMapper::toEmployeeDTO)
                .toList();

        redisCacheService.put(cacheKey, result, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));
        return result;
    }


    public boolean isAllowedShipmentDestination(Long warehouseId, Long targetWarehouseId) {
        return getAllowedWarehousesForShipment(warehouseId).stream()
                .anyMatch(w -> w.getId().equals(targetWarehouseId));
    }

}
