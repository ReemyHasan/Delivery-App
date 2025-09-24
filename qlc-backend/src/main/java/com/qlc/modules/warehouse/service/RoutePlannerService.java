package com.qlc.modules.warehouse.service;

import com.qlc.general.enums.LocationStatus;
import com.qlc.general.enums.WarehouseType;
import com.qlc.modules.warehouse.dto.request.FilterWarehousesList;
import com.qlc.modules.warehouse.dto.response.RouteStep;
import com.qlc.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import com.qlc.modules.warehouse.model.Warehouse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RoutePlannerService {


    private final WarehouseService warehouseService;
    public RoutePlannerService(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    public List<RouteStep> buildRoute(Warehouse origin, Warehouse destination) {
        List<RouteStep> route = new ArrayList<>();

        java.util.function.BiConsumer<String, Long> addStep = (key, id) -> {
            if (id != null) route.add(new RouteStep(key, id));
        };

        addStep.accept("origin_packet_shop",origin.getId());

        if (origin.getType() == WarehouseType.PACKET_SHOP) {
            Warehouse mainHub = origin.getMainWarehouse();
            WarehouseEmployeeDTO govHub = findGovernorateHub(origin);
            if (govHub != null) {
                addStep.accept("origin_governorate_hub",govHub.getId());
            }
            if (mainHub != null) {
                addStep.accept("origin_main_hub",mainHub.getId());
            }
        } else if (origin.getType() == WarehouseType.GOVERNORATE_HUB) {
            if (origin.getMainWarehouse() != null) {
                addStep.accept("origin_main_hub", origin.getMainWarehouse().getId());
            }
        }

        Warehouse sourceMain = findMainHub(origin);
        Warehouse destMain = findMainHub(destination);

        if (!sourceMain.getId().equals(destMain.getId())) {
            addStep.accept("destination_main_hub", destMain.getId());
        }

        if (destination.getType() == WarehouseType.GOVERNORATE_HUB) {
            addStep.accept("destination_governorate_hub",destination.getId());
        } else if (destination.getType() == WarehouseType.PACKET_SHOP) {
            WarehouseEmployeeDTO govHub = findGovernorateHub(destination);
            if (govHub != null) {
                addStep.accept("destination_governorate_hub", govHub.getId());
            }
            addStep.accept("destination_packet_shop", destination.getId());
        }

        return route;
    }

    private Warehouse findMainHub(Warehouse warehouse) {
        if (warehouse.getType() == WarehouseType.MAIN_HUB) return warehouse;
        return warehouse.getMainWarehouse();
    }


    private WarehouseEmployeeDTO findGovernorateHub(Warehouse warehouse) {
        return warehouseService.getEmployeeSuggestedWarehouses(
                new FilterWarehousesList(warehouse.getGovernorate().getId())).stream()
                .filter(w -> w.getType() == WarehouseType.GOVERNORATE_HUB)
                .findFirst()
                .orElse(null);

    }


    public LocationStatus determineInTransitStatus(LocationStatus current, Warehouse nextWarehouse) {
        switch (nextWarehouse.getType()) {
            case PACKET_SHOP:
                return LocationStatus.IN_TRANSIT_TO_FINAL_DESTINATION;
            case GOVERNORATE_HUB:
                return LocationStatus.IN_TRANSIT_TO_DEST_GOVERNORATE_HUB;
            case MAIN_HUB:
                if (current.getProgress() < 40) {
                    return LocationStatus.IN_TRANSIT_TO_SOURCE_MAIN_HUB;
                } else {
                    return LocationStatus.IN_TRANSIT_TO_DEST_MAIN_HUB;
                }
            default:
                return current;
        }
    }

    public LocationStatus determineAtLocationStatus(Warehouse warehouse, LocationStatus locationStatus,
                                                     List<RouteStep> expectedRoute, int stepIndex) {
        switch (warehouse.getType()) {
            case PACKET_SHOP:
                if (stepIndex == expectedRoute.size() - 1) {
                    return LocationStatus.FINAL_DESTINATION;
                } else {
                    return LocationStatus.AT_SOURCE_PACKET_SHOP;
                }
            case GOVERNORATE_HUB:
                return (locationStatus.getProgress() < 50)
                        ? LocationStatus.AT_SOURCE_GOVERNORATE_HUB
                        : LocationStatus.AT_DEST_GOVERNORATE_HUB;
            case MAIN_HUB:
                return (locationStatus.getProgress() < 50)
                        ? LocationStatus.AT_SOURCE_MAIN_HUB
                        : LocationStatus.AT_DEST_MAIN_HUB;
            default:
                return locationStatus;
        }
    }
}
