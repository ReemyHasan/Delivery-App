package com.qlc.modules.packet.mapper;

import com.qlc.modules.packet.dto.response.ShipmentPackageResponse;
import com.qlc.modules.packet.dto.response.ShipmentPackageUpdateResponse;
import com.qlc.modules.packet.model.ShipmentPackage;
import org.springframework.stereotype.Component;

import java.util.List;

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
