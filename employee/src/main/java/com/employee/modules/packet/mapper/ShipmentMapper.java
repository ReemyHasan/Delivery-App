package com.employee.modules.packet.mapper;

import com.employee.modules.packet.dto.response.*;
import com.employee.modules.packet.model.Shipment;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ShipmentMapper {

    public ShipmentResponse toDTO(Shipment shipment){
        DriverResponse driver = shipment.getAssignedDriver() != null
                ? new DriverResponseImpl(shipment.getAssignedDriver().getId(), shipment.getAssignedDriver().getFullName())
                : null;

        List<ShipmentPackageResponse> packages = shipment.getShipmentPackages() != null
                ? shipment.getShipmentPackages().stream()
                .map(sp-> new ShipmentPackageResponse(sp.getPkg().getId(),sp.getPkg().getTrackingNumber(),
                        sp.getPkg().getName(), sp.getDispatchedAt(), sp.getDeliveredAt()
                ,sp.isDispatched(),sp.isDelivered(),
                        sp.isIgnored(), sp.getPkg().getDeliveryStatus().name(),
                        sp.getPkg().getDeliveryType().name()))
                .toList()
                : null;

        WarehouseResponse fromWarehouse = shipment.getFromWarehouse() != null
                ? new WarehouseResponseImpl(shipment.getFromWarehouse().getId(),
                shipment.getFromWarehouse().getName(),
                shipment.getFromWarehouse().getCode(),
                shipment.getFromWarehouse().getAddress(),
                shipment.getFromWarehouse().getLongitude(),
                shipment.getFromWarehouse().getLatitude(),
                shipment.getFromWarehouse().getType().name())
                : null;
        WarehouseResponse toWarehouse = shipment.getToWarehouse() != null
                ? new WarehouseResponseImpl(shipment.getToWarehouse().getId(),
                shipment.getToWarehouse().getName(),
                shipment.getToWarehouse().getCode(),
                shipment.getToWarehouse().getAddress(),
                shipment.getToWarehouse().getLongitude(),
                shipment.getToWarehouse().getLatitude(),
                shipment.getToWarehouse().getType().name())
                : null;

        return new ShipmentResponse(
                shipment.getId(),
                driver,
                fromWarehouse,
                toWarehouse,
                shipment.getStatus(),
                shipment.getDispatchedAt(),
                shipment.getDeliveredAt(),
                shipment.getCreatedBy(),
                shipment.getCreatedByType(),
                shipment.getCreatedAt(),
                shipment.getUpdatedAt(),
                packages
        );
    }

}
