package com.qlc.modules.packet.dto.request;

import com.qlc.modules.warehouse.model.Warehouse;
import lombok.Data;

@Data
public class UpdatePackageLocationRequest {
    private Long currentWarehouseId;
    private Long nextWarehouseId;
    private double nextWarehouseLatitude;
    private double nextWarehouseLongitude;
}
