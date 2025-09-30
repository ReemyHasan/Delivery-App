package com.qlc.modules.packet.dto.response;

public record WarehouseResponseImpl(
        Long id,
        String name,
        String code,
        String address,
        Double longitude,
        Double latitude
) implements WarehouseResponse {
    @Override
    public Long getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getAddress() {
        return address;
    }

    @Override
    public Double getLongitude() {
        return longitude;
    }

    @Override
    public Double getLatitude() {
        return latitude;
    }
}