package com.qlc.modules.packet.dto.request;

import com.qlc.modules.packet.dto.request.PackageValidationRules.CoordinatesRequired;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDetails;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDimensions;
import jakarta.validation.constraints.NotNull;

@ValidPackageDetails
@CoordinatesRequired
@ValidPackageDimensions
public class CheckPackageBillRequest extends BasePackageRequest {



}

