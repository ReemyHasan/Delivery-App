package com.employee.modules.employee.dto.request;

import com.employee.general.utils.validation.MatchCurrentPassword;
import com.employee.general.utils.validation.MatchFields;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@MatchFields(first = "newPassword", second = "newPasswordConfirmation", message = "{PasswordConfirmation.mismatch}")
@MatchCurrentPassword( table = "employees",
        passwordField = "password",
        field = "oldPassword", message = "{password.incorrect}")
public class ChangePasswordRequest {

    @NotBlank(message = "{field.not_blank}")
    private String oldPassword;

    @NotBlank(message = "{field.not_blank}")
    @Size(min = 8, max = 30, message = "{validation.size.password}")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*\\W)(?!.* ).{8,30}$",
            message = "{pattern.password}"
    )
    @NotNull(message = "{field.not_blank}")
    private String newPassword;


    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    private String newPasswordConfirmation;

    public ChangePasswordRequest() {
    }

    public ChangePasswordRequest(String oldPassword, String newPassword, String newPasswordConfirmation) {
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
        this.newPasswordConfirmation = newPasswordConfirmation;
    }

    public String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getNewPasswordConfirmation() {
        return newPasswordConfirmation;
    }

    public void setNewPasswordConfirmation(String newPasswordConfirmation) {
        this.newPasswordConfirmation = newPasswordConfirmation;
    }
}
