package com.employee.modules.packet.dto.response;

import java.time.LocalDateTime;

public class ShipmentPackageResponse {
    private Long id;
    private String trackingNumber;
    private String name;
    private LocalDateTime dispatched_at;
    private LocalDateTime delivered_at;

    public ShipmentPackageResponse(Long id, String trackingNumber, String name, LocalDateTime dispatchedAt, LocalDateTime deliveredAt) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.name = name;
        dispatched_at = dispatchedAt;
        delivered_at = deliveredAt;
    }

    public Long getId() {
        return id;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getDispatched_at() {
        return dispatched_at;
    }

    public LocalDateTime getDelivered_at() {
        return delivered_at;
    }
}
