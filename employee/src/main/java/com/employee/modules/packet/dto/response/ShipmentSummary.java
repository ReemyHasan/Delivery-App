package com.employee.modules.packet.dto.response;

import com.employee.general.enums.ShipmentStatus;
import com.employee.modules.packet.dto.response.DriverResponse;
import com.employee.modules.packet.dto.response.WarehouseResponse;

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
