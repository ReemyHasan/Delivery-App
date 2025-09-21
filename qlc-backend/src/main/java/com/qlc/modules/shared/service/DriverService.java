package com.qlc.modules.shared.service;

import com.qlc.general.enums.WarehouseType;
import com.qlc.general.exception.CustomException;
import com.qlc.general.utils.GeoUtils;
import com.qlc.general.utils.ReferenceResolver;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.warehouse.dto.request.FilterWarehousesList;
import com.qlc.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import com.qlc.modules.warehouse.model.Warehouse;
import com.qlc.modules.warehouse.service.WarehouseService;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class DriverService {
    private final WarehouseService warehouseService;
    private final ReferenceResolver referenceResolver;

    public DriverService(WarehouseService warehouseService, ReferenceResolver referenceResolver) {
        this.warehouseService = warehouseService;
        this.referenceResolver = referenceResolver;
    }

    public Employee getClosestDriver(Long originGovernorateId, Long originCityId, Double pickupLatitude, Double pickupLongitude) {
        List<WarehouseEmployeeDTO> warehouses = warehouseService.getEmployeeSuggestedWarehouses(new FilterWarehousesList(originGovernorateId, originCityId));

        WarehouseEmployeeDTO closestWarehouse = warehouses.stream()
                .filter(w -> WarehouseType.PACKET_SHOP.equals(w.getType()))
                .filter(w -> !referenceResolver.resolve(Warehouse.class, w.getId()).getDrivers().isEmpty())
                .min(Comparator.comparingDouble(w ->
                        GeoUtils.calculateDistance(
                                pickupLatitude,
                                pickupLongitude,
                                w.getLatitude(),
                                w.getLongitude())))
                .orElse(null);

        if (closestWarehouse == null) {
            // if no driver in the city look for closest in the governorate
            FilterWarehousesList filter = new FilterWarehousesList();
            filter.setGovernorateId(originGovernorateId);
            warehouses = warehouseService.getEmployeeSuggestedWarehouses(filter);

            closestWarehouse = warehouses.stream()
                    .filter(w -> WarehouseType.PACKET_SHOP.equals(w.getType()))
                    .filter(w -> !referenceResolver.resolve(Warehouse.class, w.getId()).getDrivers().isEmpty())
                    .min(Comparator.comparingDouble(w ->
                            GeoUtils.calculateDistance(
                                    pickupLatitude,
                                    pickupLongitude,
                                    w.getLatitude(),
                                    w.getLongitude())))
                    .orElse(null);

            if(closestWarehouse == null){
                // or area not supported
                throw new CustomException(getMessage("error.no_driver_available"));
            }
        }

        Warehouse warehouse = referenceResolver.resolve(Warehouse.class, closestWarehouse.getId());
        Employee emp = warehouse.getDrivers().stream()
                .findFirst()
                .orElse(null);

        if(emp == null){
            throw new CustomException(getMessage("error.no_driver_available"));
        }

        return emp;
    }
}
