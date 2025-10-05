package com.employee.modules.packet.dto.response;

import com.employee.general.enums.ShipmentStatus;
import com.employee.modules.packet.dto.response.DriverResponse;
import com.employee.modules.packet.dto.response.ShipmentPackageResponse;
import com.employee.modules.packet.dto.response.WarehouseResponse;

import java.time.LocalDateTime;
import java.util.List;

public class ShipmentResponse {
    private Long id;
    private DriverResponse assignedDriverId;
    private WarehouseResponse fromWarehouse;
    private WarehouseResponse toWarehouse;
    private ShipmentStatus status;
    private LocalDateTime dispatchedAt;
    private LocalDateTime deliveredAt;
    private Long createdBy;
    private String createdByType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ShipmentPackageResponse> packages;

    public ShipmentResponse(Long id,
                            DriverResponse assignedDriverId,
                            WarehouseResponse fromWarehouse,
                            WarehouseResponse toWarehouse,
                            ShipmentStatus status,
                            LocalDateTime dispatchedAt,
                            LocalDateTime deliveredAt,
                            Long createdBy,
                            String createdByType,
                            LocalDateTime createdAt,
                            LocalDateTime updatedAt,
                            List<ShipmentPackageResponse> packages) {
        this.id = id;
        this.assignedDriverId = assignedDriverId;
        this.fromWarehouse = fromWarehouse;
        this.toWarehouse = toWarehouse;
        this.status = status;
        this.dispatchedAt = dispatchedAt;
        this.deliveredAt = deliveredAt;
        this.createdBy = createdBy;
        this.createdByType = createdByType;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.packages = packages;
    }

    public Long getId() {
        return id;
    }

    public DriverResponse getAssignedDriverId() {
        return assignedDriverId;
    }
    public WarehouseResponse getFromWarehouse() { return fromWarehouse; }
    public WarehouseResponse getToWarehouse() { return toWarehouse; }
    public ShipmentStatus getStatus() {
        return status;
    }

    public LocalDateTime getDispatchedAt() {
        return dispatchedAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public String getCreatedByType() {
        return createdByType;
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
