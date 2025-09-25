package com.qlc.modules.packet.dto.response;

public class ShipmentPackageResponse {
    private Long id;
    private String trackingNumber;
    private String name;

    public ShipmentPackageResponse(Long id, String trackingNumber, String name) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.name = name;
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
}
