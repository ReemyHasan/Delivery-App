package com.qlc.modules.packet.dto.response;

import com.qlc.general.enums.ShipmentStatus;

import java.time.LocalDateTime;
import java.util.List;

public class ShipmentResponse {
    private Long id;
    private Long assignedDriverId;
    private Long fromWarehouseId;
    private Long toWarehouseId;
    private ShipmentStatus status;
    private LocalDateTime dispatchedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ShipmentPackageResponse> packages;

    public ShipmentResponse(Long id,
                            Long assignedDriverId,
                            Long fromWarehouseId,
                            Long toWarehouseId,
                            ShipmentStatus status,
                            LocalDateTime dispatchedAt,
                            LocalDateTime deliveredAt,
                            LocalDateTime createdAt,
                            LocalDateTime updatedAt,
                            List<ShipmentPackageResponse> packages) {
        this.id = id;
        this.assignedDriverId = assignedDriverId;
        this.fromWarehouseId = fromWarehouseId;
        this.toWarehouseId = toWarehouseId;
        this.status = status;
        this.dispatchedAt = dispatchedAt;
        this.deliveredAt = deliveredAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.packages = packages;
    }

    public Long getId() {
        return id;
    }

    public Long getAssignedDriverId() {
        return assignedDriverId;
    }
    public Long getFromWarehouseId() {
        return fromWarehouseId;
    }
    public Long getToWarehouseId() { return toWarehouseId; }
    public ShipmentStatus getStatus() {
        return status;
    }

    public LocalDateTime getDispatchedAt() {
        return dispatchedAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<ShipmentPackageResponse> getPackages() {
        return packages;
    }
}
