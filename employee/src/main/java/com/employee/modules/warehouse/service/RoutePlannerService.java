package com.employee.modules.warehouse.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.employee.general.enums.LocationStatus;
import com.employee.general.enums.WarehouseType;
import com.employee.general.exception.CustomException;
import com.employee.modules.warehouse.dto.request.FilterWarehousesList;
import com.employee.modules.warehouse.dto.response.RouteStep;
import com.employee.modules.warehouse.dto.response.WarehouseEmployeeDTO;
import com.employee.modules.warehouse.model.Warehouse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.employee.general.enums.LocationStatus.FINAL_DESTINATION;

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

        addStep.accept("AT_SOURCE_PACKET_SHOP", origin.getId());

        if (origin.getType() == WarehouseType.PACKET_SHOP) {
            Warehouse mainHub = origin.getMainWarehouse();
            WarehouseEmployeeDTO govHub = findGovernorateHub(origin);
            if (govHub != null) {
                addStep.accept("AT_SOURCE_GOVERNORATE_HUB", govHub.getId());
            }
            if (mainHub != null) {
                addStep.accept("AT_SOURCE_MAIN_HUB", mainHub.getId());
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
            addStep.accept("AT_DEST_GOVERNORATE_HUB", destination.getId());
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
        return warehouseService.getAllWarehouses(
                        new FilterWarehousesList(warehouse.getGovernorate().getId())).stream()
                .filter(w -> w.getType() == WarehouseType.GOVERNORATE_HUB)
                .findFirst()
                .orElse(null);

    }


    private final Map<LocationStatus, List<LocationStatus>> validTransitions = Map.ofEntries(
            Map.entry(LocationStatus.AT_SOURCE_LOCATION, List.of(
                    LocationStatus.AT_SOURCE_PACKET_SHOP,
                    LocationStatus.AT_SOURCE_GOVERNORATE_HUB,
                    LocationStatus.AT_SOURCE_MAIN_HUB

            )),
            Map.entry(LocationStatus.IN_TRANSIT_TO_SOURCE_GOVERNORATE_HUB, List.of(
                    LocationStatus.AT_SOURCE_GOVERNORATE_HUB
            )),
            Map.entry(LocationStatus.IN_TRANSIT_TO_SOURCE_MAIN_HUB, List.of(
                    LocationStatus.AT_SOURCE_MAIN_HUB
                    )),
            Map.entry(LocationStatus.AT_SOURCE_GOVERNORATE_HUB, List.of(
                    LocationStatus.AT_SOURCE_MAIN_HUB
            )),
            Map.entry(LocationStatus.IN_TRANSIT_TO_DEST_MAIN_HUB, List.of(
                    LocationStatus.AT_DEST_MAIN_HUB
            )),
            Map.entry(LocationStatus.IN_TRANSIT_TO_DEST_GOVERNORATE_HUB, List.of(
                    LocationStatus.AT_DEST_GOVERNORATE_HUB
            )),
            Map.entry(LocationStatus.IN_TRANSIT_TO_DEST_PACKET_SHOP, List.of(
                    LocationStatus.AT_DEST_PACKET_SHOP
            )),
            Map.entry(LocationStatus.IN_TRANSIT_TO_FINAL_DESTINATION, List.of(
                    FINAL_DESTINATION
            )),
            Map.entry(FINAL_DESTINATION, List.of())
    );

    public LocationStatus getAllowedLocation(
            WarehouseType warehouseType,
            LocationStatus currentLocationStatus
    ) {
        List<LocationStatus> possibleNext = validTransitions.getOrDefault(currentLocationStatus, List.of());

        if (LocationStatus.FINAL_DESTINATION == currentLocationStatus) {
            return null;
        }

        if (possibleNext.isEmpty()) {
            return LocationStatus.FINAL_DESTINATION;
        }

        if (possibleNext.size() == 1) {
            return possibleNext.getFirst();
        }

        if(currentLocationStatus.equals(LocationStatus.AT_SOURCE_LOCATION)){

            return switch (warehouseType) {
                case PACKET_SHOP -> LocationStatus.AT_SOURCE_PACKET_SHOP;
                case GOVERNORATE_HUB -> LocationStatus.AT_SOURCE_GOVERNORATE_HUB;
                case MAIN_HUB -> LocationStatus.AT_SOURCE_MAIN_HUB;
            };

        }

        throw new CustomException("No valid transition for " + warehouseType +
                " from status " + currentLocationStatus);
    }



    public LocationStatus getAllowedTransitions(
            WarehouseType warehouseType,
            LocationStatus currentLocationStatus) {


        if (warehouseType == WarehouseType.MAIN_HUB &&
                (currentLocationStatus.equals(LocationStatus.AT_SOURCE_GOVERNORATE_HUB)
                        || currentLocationStatus.equals(LocationStatus.AT_SOURCE_PACKET_SHOP)
                        || currentLocationStatus.equals(LocationStatus.AT_SOURCE_LOCATION))) {
            return LocationStatus.IN_TRANSIT_TO_SOURCE_MAIN_HUB;
        }


        if (warehouseType == WarehouseType.MAIN_HUB &&
                currentLocationStatus.equals(LocationStatus.AT_SOURCE_MAIN_HUB)) {
            return LocationStatus.IN_TRANSIT_TO_DEST_MAIN_HUB;
        }


        if (warehouseType == WarehouseType.GOVERNORATE_HUB) {
            if (currentLocationStatus.getProgress() < 50) {
                return LocationStatus.IN_TRANSIT_TO_SOURCE_GOVERNORATE_HUB;
            } else {
                return LocationStatus.IN_TRANSIT_TO_DEST_GOVERNORATE_HUB;
            }
        }

        if (warehouseType == WarehouseType.PACKET_SHOP) {
            return LocationStatus.IN_TRANSIT_TO_DEST_PACKET_SHOP;

        }

        return null;
    }


    public static List<RouteStep> parseExpectedRoute(String json) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return Arrays.asList(mapper.readValue(json, RouteStep[].class));
        } catch (Exception e) {
            throw new CustomException("invalid_expected_route_json");
        }
    }

    public static int findCurrentIndex(List<RouteStep> route, Long currentWarehouseId) {
        for (int i = 0; i < route.size(); i++) {
            if (route.get(i).getWarehouseId().equals(currentWarehouseId)) {
                return i;
            }
        }
        return -1;
    }
}
