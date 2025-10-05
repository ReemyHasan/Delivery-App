package com.employee.modules.packet.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class CreateShipmentRequest {

    @NotNull(message = "Package IDs are required")
    @NotEmpty(message = "At least one package must be included")
    private List<Long> packageIds;

    private Long toWarehouseId;

    public List<Long> getPackageIds() {
        return packageIds;
    }

    public Long getToWarehouseId() {
        return toWarehouseId;
    }
}
