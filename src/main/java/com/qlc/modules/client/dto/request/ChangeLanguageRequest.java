package com.qlc.modules.client.dto.request;


import com.qlc.modules.shared.enums.Language;
import com.qlc.modules.shared.utils.validation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangeLanguageRequest {


    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = Language.class)
    @NotBlank(message = "{field.not_blank}")
    private String preferredLanguage;
}
