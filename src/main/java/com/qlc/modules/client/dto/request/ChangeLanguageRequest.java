package com.qlc.modules.client.dto.request;


import com.qlc.general.enums.Language;
import com.qlc.general.utils.validation.EnumValue;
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
