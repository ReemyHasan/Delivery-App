package com.qlc.modules.packet.dto.request;

import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.PackageShape;
import com.qlc.general.enums.TransportMode;
import com.qlc.general.utils.validation.EnumValue;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDimensions;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ValidPackageDimensions
public class EmployeeUpdatePackageRequest implements PackageDimensionAware {

    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = PackageShape.class)
    @NotBlank(message = "{field.not_blank}")
    private String packageShape;

    private Float height;
    private Float width;
    private Float length;
    private Float radius;
    private Float weight;

}
