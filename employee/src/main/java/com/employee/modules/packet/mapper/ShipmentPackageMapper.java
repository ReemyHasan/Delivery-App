package com.employee.modules.packet.mapper;

import com.employee.general.enums.DeliveryType;
import com.employee.general.enums.WarehouseType;
import com.employee.modules.packet.dto.response.ShipmentPackageResponse;
import com.employee.modules.packet.dto.response.ShipmentPackageUpdateResponse;
import com.employee.modules.packet.model.ShipmentPackage;
import org.springframework.stereotype.Component;

@Component
public class ShipmentPackageMapper {
    public ShipmentPackageUpdateResponse toDTO(ShipmentPackage shipmentPackage) {

        boolean isDoorToDoor = shipmentPackage.getPkg().getDeliveryType() == DeliveryType.DOOR_TO_DOOR;
        boolean isReceiverToDoor = shipmentPackage.getPkg().getDeliveryType() == DeliveryType.RECEIVER_TO_DOOR;
        boolean isFinalPacketShop = shipmentPackage.getPkg().getDestinationWarehouse().getType().equals(WarehouseType.PACKET_SHOP.name());
        boolean deliverableHere = !(isFinalPacketShop && (isDoorToDoor || isReceiverToDoor));

        ShipmentPackageResponse packageResponse = new ShipmentPackageResponse(shipmentPackage.getPkg().getId(),
                shipmentPackage.getPkg().getTrackingNumber(),shipmentPackage.getPkg().getName(),
                shipmentPackage.getDispatchedAt(), shipmentPackage.getDeliveredAt(),
                shipmentPackage.isDispatched(), shipmentPackage.isDelivered(), shipmentPackage.isIgnored(),
                shipmentPackage.getPkg().getDeliveryStatus().name(),
                shipmentPackage.getPkg().getDeliveryType().name(),
                deliverableHere,
                shipmentPackage.getPkg().getPaymentStatus().name()
        );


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

    public static ShipmentPackageResponse toSummaryDTO(ShipmentPackage shipmentPackage) {

        boolean isDoorToDoor = shipmentPackage.getPkg().getDeliveryType() == DeliveryType.DOOR_TO_DOOR;
        boolean isReceiverToDoor = shipmentPackage.getPkg().getDeliveryType() == DeliveryType.RECEIVER_TO_DOOR;
        boolean isFinalPacketShop = shipmentPackage.getShipment().getToWarehouse().getType().equals(WarehouseType.PACKET_SHOP);
        boolean deliverableHere = !(isFinalPacketShop && (isDoorToDoor || isReceiverToDoor));

        System.out.println("is Door "+ (isDoorToDoor || isReceiverToDoor));
        System.out.println("isFinalPacketShop "+ isFinalPacketShop);
        System.out.println("deliverableHere "+ deliverableHere);

        return new ShipmentPackageResponse(shipmentPackage.getPkg().getId(),
                shipmentPackage.getPkg().getTrackingNumber(),shipmentPackage.getPkg().getName(),
                shipmentPackage.getDispatchedAt(), shipmentPackage.getDeliveredAt(),
                shipmentPackage.isDispatched(), shipmentPackage.isDelivered(), shipmentPackage.isIgnored(),
                shipmentPackage.getPkg().getDeliveryStatus().name(),
                shipmentPackage.getPkg().getDeliveryType().name(),
                deliverableHere,
                shipmentPackage.getPkg().getPaymentStatus().name()
        );
    }
}
