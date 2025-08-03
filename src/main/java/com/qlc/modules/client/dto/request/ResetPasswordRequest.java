package com.qlc.modules.client.dto.request;


import com.qlc.modules.shared.utils.validation.MatchFields;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@MatchFields(first = "newPassword", second = "newPasswordConfirmation", message = "{password_confirmation.mismatch}")

@Data
@AllArgsConstructor
@NoArgsConstructor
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
}
