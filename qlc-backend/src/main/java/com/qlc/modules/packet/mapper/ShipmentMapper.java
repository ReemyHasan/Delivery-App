package com.qlc.modules.packet.mapper;

import com.qlc.modules.packet.dto.response.ShipmentPackageResponse;
import com.qlc.modules.packet.dto.response.ShipmentResponse;
import com.qlc.modules.packet.dto.response.ShipmentSummaryRecord;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.Shipment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ShipmentMapper {

    public ShipmentResponse toDTO(Shipment shipment){
        Long driverId = shipment.getAssignedDriver() != null
                ? shipment.getAssignedDriver().getId()
                : null;

        List<ShipmentPackageResponse> packages = shipment.getShipmentPackages() != null
                ? shipment.getShipmentPackages().stream()
                .map(pkg-> new ShipmentPackageResponse(pkg.getId(),pkg.getTrackingNumber(),pkg.getName()))
                .toList()
                : null;

        return new ShipmentResponse(
                shipment.getId(),
                driverId,
                shipment.getFromWarehouse().getId(),
                shipment.getToWarehouse().getId(),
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

    public ShipmentSummaryRecord toSummaryRecord(Shipment shipment){
        Long driverId = shipment.getAssignedDriver() != null
                ? shipment.getAssignedDriver().getId()
                : null;



        return new ShipmentSummaryRecord(
                shipment.getId(),
                driverId,
                shipment.getFromWarehouse().getId(),
                shipment.getToWarehouse().getId(),
                shipment.getStatus(),
                shipment.getDispatchedAt(),
                shipment.getDeliveredAt(),
                shipment.getCreatedBy(),
                shipment.getCreatedByType(),
                shipment.getCreatedAt(),
                shipment.getUpdatedAt()
        );
    }
}
