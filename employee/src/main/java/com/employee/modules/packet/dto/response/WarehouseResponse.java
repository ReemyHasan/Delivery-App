package com.employee.modules.packet.dto.response;

public interface WarehouseResponse {
    Long getId();
    String getName();
    String getCode();
    String getType();
    String getAddress();
    Double getLongitude();
    Double getLatitude();
}