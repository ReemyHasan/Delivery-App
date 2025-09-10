package com.qlc.modules.packet.dto.request;

import com.qlc.modules.packet.dto.request.PackageValidationRules.CoordinatesRequired;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDetails;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDimensions;
import jakarta.validation.constraints.NotNull;

@ValidPackageDetails
@CoordinatesRequired
@ValidPackageDimensions
public class CheckPackageBillRequest extends BasePackageRequest {


    @NotNull(message = "{origin_packet_shop_must_provided}")
    private Long originWarehouseId;

    @NotNull(message = "{destination_packet_shop_must_provided}")
    private Long destinationWarehouseId;

    public Long getOriginWarehouseId() {
        return originWarehouseId;
    }

    public void setOriginWarehouseId(Long originWarehouseId) {
        this.originWarehouseId = originWarehouseId;
    }

    public Long getDestinationWarehouseId() {
        return destinationWarehouseId;
    }

    public void setDestinationWarehouseId(Long destinationWarehouseId) {
        this.destinationWarehouseId = destinationWarehouseId;
    }
}

