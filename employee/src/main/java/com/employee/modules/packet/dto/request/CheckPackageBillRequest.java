package com.employee.modules.packet.dto.request;

import com.employee.modules.packet.dto.request.PackageValidationRules.CoordinatesRequired;
import com.employee.modules.packet.dto.request.PackageValidationRules.ValidPackageDetails;
import com.employee.modules.packet.dto.request.PackageValidationRules.ValidPackageDimensions;

@ValidPackageDetails
@CoordinatesRequired
@ValidPackageDimensions
public class CheckPackageBillRequest extends BasePackageRequest {



}

