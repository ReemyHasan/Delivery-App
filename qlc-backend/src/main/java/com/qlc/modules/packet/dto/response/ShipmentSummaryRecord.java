package com.qlc.modules.packet.dto.response;

import com.qlc.general.enums.ShipmentStatus;

import java.time.LocalDateTime;
import java.util.List;

public record ShipmentSummaryRecord (
    Long id,
    Long assignedDriverId,
    Long fromWarehouseId,
    Long toWarehouseId,
    ShipmentStatus status,
    LocalDateTime dispatchedAt,
    LocalDateTime deliveredAt,
    Long createdBy,
    String createdByType,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
){}
