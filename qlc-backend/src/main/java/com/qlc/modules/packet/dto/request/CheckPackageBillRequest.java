package com.qlc.modules.packet.dto.request;

import com.qlc.modules.packet.dto.request.PackageValidationRules.CoordinatesRequired;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDetails;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDimensions;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@ValidPackageDetails
@CoordinatesRequired
@ValidPackageDimensions
public class CheckPackageBillRequest extends BasePackageRequest {


    @NotNull(message = "{origin_packet_shop_must_provided}")
    private Long originWarehouseId;

    @NotNull(message = "{destination_packet_shop_must_provided}")
    private Long destinationWarehouseId;


}

