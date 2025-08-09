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

@Data
@NoArgsConstructor
@AllArgsConstructor
@ValidPackage
public class CreatePackageRequest {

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


    private String senderMobile;
    private String senderNationalId;

    private String receiverMobile;

    private Long originGovernorateId;
    private Long originCityId;
    private Long destinationGovernorateId;
    private Long destinationCityId;

    private Float lastDestinationLatitude;
    private Float lastDestinationLongitude;


    private Float pickupLatitude;
    private Float pickupLongitude;

}
