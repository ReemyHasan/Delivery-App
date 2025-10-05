package com.employee.modules.shared.dto.request;


import com.employee.general.utils.validation.MatchFields;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


@MatchFields(first = "newPassword", second = "newPasswordConfirmation", message = "{password_confirmation.mismatch}")
public class ResetPasswordRequest {

    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*\\W)(?!.* ).{8,30}$",
            message = "{pattern.password}"
    )
    @Size(min = 8, max = 30, message = "{validation.size.password}")
    @NotNull(message = "{field.not_blank}")
    private String newPassword;


    @NotNull(message = "{field.not_blank}")
    @NotBlank(message = "{field.not_blank}")
    private String newPasswordConfirmation;

    public ResetPasswordRequest() {
    }

    public ResetPasswordRequest(String newPassword, String newPasswordConfirmation) {
        this.newPassword = newPassword;
        this.newPasswordConfirmation = newPasswordConfirmation;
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
