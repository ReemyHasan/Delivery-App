package com.employee.modules.shared.dto.request;


import com.employee.general.enums.OtpType;
import com.employee.general.utils.validation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class VerifyOtpRequest {

    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    @Pattern(
            regexp = "^\\+963[936485][0-9]{8}$",
            message = "{pattern.phone_number}"  // Example: "Phone number must start with 09 and be 10 digits (valid prefixes: 093, 096, etc.)"
    )
    private String phoneNumber;

    @EnumValue(enumClass = OtpType.class)
    @NotBlank(message = "{field.not_blank}")
    private String type;

    @NotBlank(message = "{field.not_blank}")
    private String code;

    public VerifyOtpRequest() {
    }

    public VerifyOtpRequest(String phoneNumber, String type, String code) {
        this.phoneNumber = phoneNumber;
        this.type = type;
        this.code = code;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
