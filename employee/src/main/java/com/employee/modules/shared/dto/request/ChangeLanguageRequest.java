package com.employee.modules.shared.dto.request;


import com.employee.general.enums.Language;
import com.employee.general.utils.validation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ChangeLanguageRequest {


    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = Language.class)
    @NotBlank(message = "{field.not_blank}")
    private String preferredLanguage;

    public ChangeLanguageRequest() {
    }

    public ChangeLanguageRequest(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }
}
