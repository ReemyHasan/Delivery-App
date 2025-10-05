package com.employee.modules.packet.dto.response;

import java.time.LocalDateTime;

public class ShipmentPackageUpdateResponse {

    private Long id;
    private ShipmentPackageResponse shipmentPackage;
    private Long shipmentId;
    private boolean dispatched;
    private LocalDateTime dispatchedAt;
    private boolean delivered;
    private LocalDateTime deliveredAt;
    private boolean ignored;
    private String ignoredReason;

    public ShipmentPackageUpdateResponse(Long id, ShipmentPackageResponse shipmentPackage, Long shipmentId, boolean dispatched, LocalDateTime dispatchedAt, boolean delivered, LocalDateTime deliveredAt, boolean ignored, String ignoredReason) {
        this.id = id;
        this.shipmentPackage = shipmentPackage;
        this.shipmentId = shipmentId;
        this.dispatched = dispatched;
        this.dispatchedAt = dispatchedAt;
        this.delivered = delivered;
        this.deliveredAt = deliveredAt;
        this.ignored = ignored;
        this.ignoredReason = ignoredReason;
    }

    public Long getId() {
        return id;
    }

    public ShipmentPackageResponse getShipmentPackage() {
        return shipmentPackage;
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public boolean isDispatched() {
        return dispatched;
    }

    public LocalDateTime getDispatchedAt() {
        return dispatchedAt;
    }

    public boolean isDelivered() {
        return delivered;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public boolean isIgnored() {
        return ignored;
    }

    public String getIgnoredReason() {
        return ignoredReason;
    }
}
