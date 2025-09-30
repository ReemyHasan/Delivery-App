package com.qlc.modules.packet.dto.response;

import com.qlc.general.enums.ShipmentStatus;

import java.time.LocalDateTime;

public interface ShipmentSummary {
    Long getId();
    DriverResponse getAssignedDriver();
    WarehouseResponse getFromWarehouse();
    WarehouseResponse getToWarehouse();
    ShipmentStatus getStatus();
    LocalDateTime getDispatchedAt();
    LocalDateTime getDeliveredAt();
    Long getCreatedBy();
    String getCreatedByType();
    LocalDateTime getCreatedAt();
    LocalDateTime getUpdatedAt();
}
