package com.qlc.modules.client.dto.request;

import com.qlc.modules.shared.utils.validation.MatchCurrentPassword;
import com.qlc.modules.shared.utils.validation.MatchFields;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@MatchFields(first = "newPassword", second = "newPasswordConfirmation", message = "{PasswordConfirmation.mismatch}")
@MatchCurrentPassword( table = "clients",
        passwordField = "password",
        field = "oldPassword", message = "{password.incorrect}")
@Data
@AllArgsConstructor
@NoArgsConstructor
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
}
