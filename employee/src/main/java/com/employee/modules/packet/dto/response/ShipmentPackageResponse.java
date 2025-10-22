package com.employee.modules.packet.dto.response;

import java.time.LocalDateTime;

public class ShipmentPackageResponse {
    private Long id;
    private String trackingNumber;
    private String name;
    private LocalDateTime dispatched_at;
    private LocalDateTime delivered_at;
    private boolean dispatched;
    private boolean delivered;
    private boolean ignored;
    private String deliveryStatus;
    private String deliveryType;
    private boolean deliverableHere;
    private String paymentStatus;

    public ShipmentPackageResponse(Long id, String trackingNumber, String name,
                                   LocalDateTime dispatchedAt, LocalDateTime deliveredAt,
                                   boolean dispatched, boolean delivered, boolean ignored,
                                   String deliveryStatus,
                                   String deliveryType,
                                   boolean deliverableHere,
                                   String paymentStatus
    ) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.name = name;
        this.dispatched_at = dispatchedAt;
        this.delivered_at = deliveredAt;
        this.dispatched = dispatched;
        this.delivered = delivered;
        this.ignored = ignored;
        this.deliveryStatus = deliveryStatus;
        this.deliveryType = deliveryType;
        this.deliverableHere = deliverableHere;
        this.paymentStatus = paymentStatus;

    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public boolean isDeliverableHere() {
        return deliverableHere;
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

    public boolean isDispatched() {
        return dispatched;
    }

    public boolean isDelivered() {
        return delivered;
    }

    public boolean isIgnored() {
        return ignored;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public String getDeliveryType() {
        return deliveryType;
    }
}
