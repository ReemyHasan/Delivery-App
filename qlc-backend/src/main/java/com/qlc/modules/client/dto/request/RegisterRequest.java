package com.qlc.modules.client.dto.request;

import com.qlc.modules.client.model.Client;
import com.qlc.general.utils.validation.MatchFields;
import com.qlc.general.utils.validation.Unique;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@MatchFields(first = "password", second = "passwordConfirmation", message = "{password_confirmation.mismatch}")

public class RegisterRequest {

//    @NotNull(message = "{field.not_blank}")
//    @NotBlank(message = "{field.not_blank}")
//    @Size(min = 2, max = 30, message = "{Size.name}")
//    private String fullName;
//
//    @NotNull(message = "{field.not_blank}")
//    @NotBlank(message = "{field.not_blank}")
//    @Size(min = 2, max = 30, message = "{Size.name}")
//    private String nationalId;


    @NotNull(message = "{field.not_blank}")
    @Unique(entity = Client.class, fieldName = "phoneNumber", message = "{unique.phone_number}")
    @NotBlank(message = "{field.not_blank}")
    @Pattern(
            regexp = "^\\+963[936485][0-9]{8}$",
            message = "{pattern.phone_number}"  // Example: "Phone number must start with 09 and be 10 digits (valid prefixes: 093, 096, etc.)"
    )
    private String phoneNumber;

    @NotBlank(message = "{field.not_blank}")
    @Size(min = 8, max = 30, message = "{validation.size.password}")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*\\W)(?!.* ).{8,30}$",
            message = "{pattern.password}"
    )
    @NotNull(message = "{field.not_blank}")
    private String password;


    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    private String passwordConfirmation;


    private String fcmToken;

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

    public RegisterRequest(String phoneNumber, String password, String passwordConfirmation) {
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.passwordConfirmation = passwordConfirmation;
    }

    public RegisterRequest() {
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPasswordConfirmation() {
        return passwordConfirmation;
    }

    public void setPasswordConfirmation(String passwordConfirmation) {
        this.passwordConfirmation = passwordConfirmation;
    }
}
