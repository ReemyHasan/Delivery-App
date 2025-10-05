package com.employee.modules.employee.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public class EmployeeLoginRequest {


    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    private String phoneNumber;

    @NotBlank(message = "{field.not_blank}")
    @NotNull(message = "{field.not_blank}")
    private String password;

    private String fcmToken;

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

    protected EmployeeLoginRequest() {
    }

    protected EmployeeLoginRequest(String phoneNumber, String password) {
        this.phoneNumber = phoneNumber;
        this.password = password;
    }

    private EmployeeLoginRequest(Builder builder) {
        this.phoneNumber = builder.phoneNumber;
        this.password = builder.password;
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

    public static class Builder {
        private String phoneNumber;
        private String password;

        public Builder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }
        public Builder password(String password) {
            this.password = password;
            return this;
        }
        public EmployeeLoginRequest build() {
            return new EmployeeLoginRequest(this);
        }
    }
    public static Builder builder() {
        return new Builder();
    }
}
