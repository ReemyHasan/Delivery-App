package com.qlc.modules.packet.dto.request;


import com.qlc.modules.packet.dto.request.PackageValidationRules.CoordinatesRequired;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDetails;
import com.qlc.modules.packet.dto.request.PackageValidationRules.ValidPackageDimensions;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ValidPackageDetails
@CoordinatesRequired
@ValidPackageDimensions
public class CreatePackageRequest extends BasePackageRequest {

    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    private String name;

    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    @Pattern(
            regexp = "^\\+963[936485][0-9]{8}$",
            message = "{pattern.phone_number}"  // Example: "Phone number must start with 09 and be 10 digits (valid prefixes: 093, 096, etc.)"
    )
    private String senderMobile;


    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    @Pattern(
            regexp = "^\\+963[936485][0-9]{8}$",
            message = "{pattern.phone_number}"  // Example: "Phone number must start with 09 and be 10 digits (valid prefixes: 093, 096, etc.)"
    )
    private String receiverMobile;



    @NotNull(message = "{field.not_blank}")
    private Long paymentMethodId;

    @NotNull(message = "{origin_packet_shop_must_provided}")
    private Long originWarehouseId;

    @NotNull(message = "{destination_packet_shop_must_provided}")
    private Long destinationWarehouseId;


    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    private String receiverFullName;

    private String senderAddress;

    private String receiverAddress;


}
