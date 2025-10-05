package com.employee.modules.warehouse.dto.response;

public class RouteStep {
    private String stepName;   // e.g. "origin_packet_shop"
    private Long warehouseId;  // e.g. 12

    public RouteStep() {}

    public RouteStep(String stepName, Long warehouseId) {
        this.stepName = stepName;
        this.warehouseId = warehouseId;
    }

    public String getStepName() {
        return stepName;
    }

    public void setStepName(String stepName) {
        this.stepName = stepName;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }
}

