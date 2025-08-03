package com.qlc.modules.client.dto.request;


import com.qlc.modules.shared.enums.OtpType;
import com.qlc.modules.shared.utils.validation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerifyOtpRequest {

    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    @Pattern(
            regexp = "^09[936485][0-9]{7}$",
            message = "{pattern.phone_number}"  // Example: "Phone number must start with 09 and be 10 digits (valid prefixes: 093, 096, etc.)"
    )
    private String phoneNumber;

    @EnumValue(enumClass = OtpType.class)
    @NotBlank(message = "{field.not_blank}")
    private String type;

    @NotBlank(message = "{field.not_blank}")
    private String code;
}
