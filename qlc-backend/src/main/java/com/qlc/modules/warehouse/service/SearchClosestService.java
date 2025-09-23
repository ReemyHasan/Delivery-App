package com.qlc.modules.warehouse.service;

import com.qlc.general.enums.WarehouseType;
import com.qlc.general.exception.CustomException;
import com.qlc.general.utils.GeoUtils;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.warehouse.dto.request.FilterWarehousesList;
import com.qlc.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import com.qlc.modules.warehouse.model.Warehouse;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class SearchClosestService {
    private final WarehouseService warehouseService;
    private final ReferenceResolver referenceResolver;

    public SearchClosestService(WarehouseService warehouseService, ReferenceResolver referenceResolver) {
        this.warehouseService = warehouseService;
        this.referenceResolver = referenceResolver;
    }

    public Employee findClosestDriver(Long governorateId, Long cityId, Double latitude, Double longitude, Long assignedWarehouseId) {
        Warehouse warehouse;

        if (assignedWarehouseId != null) {
            warehouse = referenceResolver.find(Warehouse.class, assignedWarehouseId);
            if (warehouse.getEmployees().isEmpty()) {
                throw new CustomException(getMessage("error.no_driver_available"));
            }
        } else {
            Long warehouseId = findClosestPacketShopId(governorateId, cityId, latitude, longitude, true);
            warehouse = referenceResolver.find(Warehouse.class, warehouseId);
        }


        Optional<Employee> driver = warehouse.getEmployees().stream()
                .filter(e -> e.getRole().getName().equals("Driver")) // adapt if role enum/class differs
                .findFirst();

        if (driver.isPresent()) {
            return driver.get();
        }

        return warehouse.getEmployees().stream()
                .findFirst()
                .orElseThrow(() -> new CustomException(getMessage("error.no_driver_available")));

    }

    public Long findClosestPacketShopId(Long governorateId, Long cityId, Double latitude, Double longitude, boolean requireDriver) {
        List<WarehouseEmployeeDTO> warehouses = warehouseService.getEmployeeSuggestedWarehouses(new FilterWarehousesList(governorateId, cityId));

        WarehouseEmployeeDTO closest = findClosestAllowedWarehouse(warehouses, latitude, longitude, requireDriver);

        if (closest == null) {
            FilterWarehousesList filter = new FilterWarehousesList();
            filter.setGovernorateId(governorateId);
            warehouses = warehouseService.getEmployeeSuggestedWarehouses(filter);

            closest = findClosestAllowedWarehouse(warehouses, latitude, longitude, requireDriver);
        }

        if (closest == null) {
            throw new CustomException(getMessage(requireDriver ? "error.no_driver_available" : "error.no_packet_shop_available"));
        }

        return closest.getId();
    }

    /**
     * Finds the closest allowed warehouse (PACKET_SHOP or GOVERNORATE_HUB)
     * optionally requiring at least one driver.
     */
    private WarehouseEmployeeDTO findClosestAllowedWarehouse(List<WarehouseEmployeeDTO> warehouses,
                                                             Double latitude,
                                                             Double longitude,
                                                             boolean requireDriver) {
        return warehouses.stream()
                .filter(w -> isAllowedWarehouseType(w.getType()))
                .filter(w -> !requireDriver || !referenceResolver.resolve(Warehouse.class, w.getId()).getDrivers().isEmpty())
                .min(Comparator.comparingDouble(w ->
                        GeoUtils.calculateDistance(latitude, longitude, w.getLatitude(), w.getLongitude())))
                .orElse(null);
    }

    private boolean isAllowedWarehouseType(WarehouseType type) {
        return type == WarehouseType.PACKET_SHOP || type == WarehouseType.GOVERNORATE_HUB;
    }
}
