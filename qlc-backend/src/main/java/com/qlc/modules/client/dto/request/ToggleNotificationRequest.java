package com.qlc.modules.client.dto.request;

import com.qlc.general.enums.NotificationType;
import com.qlc.general.utils.validation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ToggleNotificationRequest {


    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = NotificationType.class)
    @NotBlank(message = "{field.not_blank}")
    private String type;
    private boolean isEnabled = false;

    public ToggleNotificationRequest(String type, boolean isEnabled) {
        this.type = type;
        this.isEnabled = isEnabled;
    }


    public String getType() {
        return type;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

}
