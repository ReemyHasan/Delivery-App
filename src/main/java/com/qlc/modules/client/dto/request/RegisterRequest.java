package com.qlc.modules.client.dto.request;

import com.qlc.modules.client.model.Client;
import com.qlc.modules.shared.utils.validation.MatchFields;
import com.qlc.modules.shared.utils.validation.Unique;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@MatchFields(first = "password", second = "passwordConfirmation", message = "{PasswordConfirmation.mismatch}")
@Data
@AllArgsConstructor
@NoArgsConstructor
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
            regexp = "^09[936485][0-9]{7}$",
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

}
