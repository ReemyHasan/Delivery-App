package com.qlc.modules.packet.dto.response;

import com.qlc.modules.warehouse.model.Warehouse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class PackageContext {
    private Warehouse originWarehouse;
    private Warehouse destinationWarehouse;
    private double pickupLat;
    private double pickupLon;
    private double destLat;
    private double destLon;
    private double distance;
    private double size;
    private PackageBillDTO bill;
}
