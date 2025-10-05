package com.employee.modules.packet.mapper;

import com.employee.modules.packet.dto.response.ShipmentPackageResponse;
import com.employee.modules.packet.dto.response.ShipmentPackageUpdateResponse;
import com.employee.modules.packet.model.ShipmentPackage;
import org.springframework.stereotype.Component;

@Component
public class ShipmentPackageMapper {
    public ShipmentPackageUpdateResponse toDTO(ShipmentPackage shipmentPackage) {


        ShipmentPackageResponse packageResponse = new ShipmentPackageResponse(shipmentPackage.getPkg().getId(),shipmentPackage.getPkg().getTrackingNumber(),shipmentPackage.getPkg().getName(), shipmentPackage.getDispatchedAt(), shipmentPackage.getDeliveredAt());


        return new ShipmentPackageUpdateResponse(
                shipmentPackage.getId(),
                packageResponse,
                shipmentPackage.getShipment() != null ? shipmentPackage.getShipment().getId() : null,
                shipmentPackage.isDispatched(),
                shipmentPackage.getDispatchedAt(),
                shipmentPackage.isDelivered(),
                shipmentPackage.getDeliveredAt(),
                shipmentPackage.isIgnored(),
                shipmentPackage.getIgnoredReason()
        );
    }
}
