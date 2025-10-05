package com.employee.modules.packet.dto.request;


public class UpdatePackageLocationRequest {
    private Long currentWarehouseId;
    private Long nextWarehouseId;

    public Long getCurrentWarehouseId() {
        return currentWarehouseId;
    }

    public void setCurrentWarehouseId(Long currentWarehouseId) {
        this.currentWarehouseId = currentWarehouseId;
    }

    public Long getNextWarehouseId() {
        return nextWarehouseId;
    }

    public void setNextWarehouseId(Long nextWarehouseId) {
        this.nextWarehouseId = nextWarehouseId;
    }
}
