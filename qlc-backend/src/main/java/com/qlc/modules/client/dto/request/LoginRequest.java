package com.qlc.modules.client.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public class LoginRequest {

    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    private String phoneNumber;

    @NotBlank(message = "{field.not_blank}")
    @NotNull(message = "{field.not_blank}")
    private String password;

    private String fcmToken;

    public LoginRequest(String phoneNumber, String password) {
        this.phoneNumber = phoneNumber;
        this.password = password;
    }

    public LoginRequest() {
    }

    public String getFcmToken() {
        return fcmToken;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPassword() {
        return password;
    }

}
