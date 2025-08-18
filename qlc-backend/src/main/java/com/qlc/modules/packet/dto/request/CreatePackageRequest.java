package com.qlc.modules.packet.dto.request;


import com.qlc.general.enums.DeliveryType;
import com.qlc.general.enums.PackageShape;
import com.qlc.general.enums.TransportMode;
import com.qlc.general.utils.validation.EnumValue;
import com.qlc.general.utils.validation.Unique;
import com.qlc.modules.client.model.Client;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ValidPackage
public class CreatePackageRequest extends BasePackageRequest {


    private String senderMobile;
    private String senderNationalId;


    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    @Pattern(
            regexp = "^09[936485][0-9]{7}$",
            message = "{pattern.phone_number}"  // Example: "Phone number must start with 09 and be 10 digits (valid prefixes: 093, 096, etc.)"
    )
    private String receiverMobile;


}
