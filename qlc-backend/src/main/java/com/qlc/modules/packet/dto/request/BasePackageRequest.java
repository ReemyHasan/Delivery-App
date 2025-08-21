package com.qlc.modules.packet.dto.request;

import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.PackageShape;
import com.qlc.general.enums.TransportMode;
import com.qlc.general.utils.validation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BasePackageRequest {

    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = TransportMode.class)
    @NotBlank(message = "{field.not_blank}")
    private String transportMode;

    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = DeliveryType.class)
    @NotBlank(message = "{field.not_blank}")
    private String deliveryType;

    @NotNull(message = "{field.not_blank}")
    private Long paymentMethodId;

    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = PackageShape.class)
    @NotBlank(message = "{field.not_blank}")
    private String packageShape;

    private Float height;
    private Float width;
    private Float length;
    private Float radius;
    private Float weight;


    private Long originGovernorateId;
    private Long originCityId;
    private Long originWarehouseId;

    private Long destinationGovernorateId;
    private Long destinationCityId;
    private Long destinationWarehouseId;

    private Double lastDestinationLatitude;
    private Double lastDestinationLongitude;


    private Double pickupLatitude;
    private Double pickupLongitude;

}
