package com.qlc.modules.packet.dto.request;

import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDetails;
import lombok.Data;

@Data
@ValidPackageDetails
public class SimulateCreatePackage extends BasePackageRequest {
}
