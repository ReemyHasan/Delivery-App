package com.qlc.modules.packet.dto.request;

import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDetails;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDimensions;
import lombok.Data;

@Data
@ValidPackageDetails
@ValidPackageDimensions
public class SimulateCreatePackage extends BasePackageRequest {
}
