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
import java.util.Set;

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

        addStep.accept("AT_SOURCE_PACKET_SHOP",origin.getId());

        if (origin.getType() == WarehouseType.PACKET_SHOP) {
            Warehouse mainHub = origin.getMainWarehouse();
            WarehouseEmployeeDTO govHub = findGovernorateHub(origin);
            if (govHub != null) {
                addStep.accept("AT_SOURCE_GOVERNORATE_HUB",govHub.getId());
            }
            if (mainHub != null) {
                addStep.accept("AT_SOURCE_MAIN_HUB",mainHub.getId());
            }
        } else if (origin.getType() == WarehouseType.GOVERNORATE_HUB) {
            if (origin.getMainWarehouse() != null) {
                addStep.accept("AT_SOURCE_MAIN_HUB", origin.getMainWarehouse().getId());
            }
        }

        Warehouse sourceMain = findMainHub(origin);
        Warehouse destMain = findMainHub(destination);

        if (!sourceMain.getId().equals(destMain.getId())) {
            addStep.accept("AT_DEST_MAIN_HUB", destMain.getId());
        }

        if (destination.getType() == WarehouseType.GOVERNORATE_HUB) {
            addStep.accept("AT_DEST_GOVERNORATE_HUB",destination.getId());
        } else if (destination.getType() == WarehouseType.PACKET_SHOP) {
            WarehouseEmployeeDTO govHub = findGovernorateHub(destination);
            if (govHub != null) {
                addStep.accept("AT_DEST_GOVERNORATE_HUB", govHub.getId());
            }
            addStep.accept("AT_DEST_PACKET_SHOP", destination.getId());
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


    private final Map<LocationStatus, List<LocationStatus>> validTransitions = Map.ofEntries(
            Map.entry(LocationStatus.AT_SOURCE_LOCATION, List.of(
                    LocationStatus.AT_SOURCE_PACKET_SHOP,
                    LocationStatus.AT_SOURCE_GOVERNORATE_HUB
            )),
            Map.entry(LocationStatus.AT_SOURCE_PACKET_SHOP, List.of(
                    LocationStatus.AT_SOURCE_GOVERNORATE_HUB,
                    LocationStatus.AT_SOURCE_MAIN_HUB
            )),
            Map.entry(LocationStatus.AT_SOURCE_GOVERNORATE_HUB, List.of(
                    LocationStatus.AT_SOURCE_MAIN_HUB
            )),
            Map.entry(LocationStatus.AT_SOURCE_MAIN_HUB, List.of(
                    LocationStatus.AT_DEST_MAIN_HUB
            )),
            Map.entry(LocationStatus.AT_DEST_MAIN_HUB, List.of(
                    LocationStatus.AT_DEST_GOVERNORATE_HUB,
                    LocationStatus.AT_DEST_PACKET_SHOP
            )),
            Map.entry(LocationStatus.AT_DEST_GOVERNORATE_HUB, List.of(
                    LocationStatus.AT_DEST_PACKET_SHOP,
                    LocationStatus.FINAL_DESTINATION
            )),
            Map.entry(LocationStatus.AT_DEST_PACKET_SHOP, List.of(
                    LocationStatus.FINAL_DESTINATION
            )),
            Map.entry(LocationStatus.FINAL_DESTINATION, List.of())
    );

    public boolean isTransitionAllowed(LocationStatus current, LocationStatus requested) {
        return validTransitions.getOrDefault(current, List.of()).contains(requested);
    }

    public Long findWarehouseIdForStatus(List<RouteStep> expectedRoute, LocationStatus requestedStatus) {

        return expectedRoute.stream()
                .filter(step -> step.getStepName().equals(requestedStatus.name()))
                .map(RouteStep::getWarehouseId)
                .findFirst()
                .orElse(null);
    }

    public static final Set<LocationStatus> inTransitStatuses = Set.of(
            LocationStatus.IN_TRANSIT_TO_SOURCE_GOVERNORATE_HUB,
            LocationStatus.IN_TRANSIT_TO_SOURCE_MAIN_HUB,
            LocationStatus.IN_TRANSIT_TO_DEST_MAIN_HUB,
            LocationStatus.IN_TRANSIT_TO_DEST_GOVERNORATE_HUB,
            LocationStatus.IN_TRANSIT_TO_DEST_PACKET_SHOP,
            LocationStatus.IN_TRANSIT_TO_FINAL_DESTINATION
    );
    public static final Map<LocationStatus, List<LocationStatus>> validInTransitTransitions = Map.ofEntries(
            Map.entry(LocationStatus.AT_SOURCE_PACKET_SHOP, List.of(LocationStatus.IN_TRANSIT_TO_SOURCE_GOVERNORATE_HUB, LocationStatus.IN_TRANSIT_TO_SOURCE_MAIN_HUB)),
            Map.entry(LocationStatus.AT_SOURCE_GOVERNORATE_HUB, List.of(LocationStatus.IN_TRANSIT_TO_SOURCE_MAIN_HUB)),
            Map.entry(LocationStatus.AT_SOURCE_MAIN_HUB, List.of(LocationStatus.IN_TRANSIT_TO_DEST_MAIN_HUB)),
            Map.entry(LocationStatus.AT_DEST_MAIN_HUB, List.of(LocationStatus.IN_TRANSIT_TO_DEST_GOVERNORATE_HUB, LocationStatus.IN_TRANSIT_TO_DEST_PACKET_SHOP)),
            Map.entry(LocationStatus.AT_DEST_GOVERNORATE_HUB, List.of(LocationStatus.IN_TRANSIT_TO_DEST_PACKET_SHOP, LocationStatus.IN_TRANSIT_TO_FINAL_DESTINATION)),
            Map.entry(LocationStatus.AT_DEST_PACKET_SHOP, List.of(LocationStatus.IN_TRANSIT_TO_FINAL_DESTINATION))
    );

    private final Map<LocationStatus, LocationStatus> nextAtStatusForInTransit = Map.of(
            LocationStatus.IN_TRANSIT_TO_SOURCE_GOVERNORATE_HUB, LocationStatus.AT_SOURCE_GOVERNORATE_HUB,
            LocationStatus.IN_TRANSIT_TO_SOURCE_MAIN_HUB, LocationStatus.AT_SOURCE_MAIN_HUB,
            LocationStatus.IN_TRANSIT_TO_DEST_MAIN_HUB, LocationStatus.AT_DEST_MAIN_HUB,
            LocationStatus.IN_TRANSIT_TO_DEST_GOVERNORATE_HUB, LocationStatus.AT_DEST_GOVERNORATE_HUB,
            LocationStatus.IN_TRANSIT_TO_DEST_PACKET_SHOP, LocationStatus.AT_DEST_PACKET_SHOP,
            LocationStatus.IN_TRANSIT_TO_FINAL_DESTINATION, LocationStatus.FINAL_DESTINATION
    );

    public LocationStatus findNextAtStatusAfterInTransit(LocationStatus inTransitStatus) {
        return nextAtStatusForInTransit.get(inTransitStatus);
    }
}
