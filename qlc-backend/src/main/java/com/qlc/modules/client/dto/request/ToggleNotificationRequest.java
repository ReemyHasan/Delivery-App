package com.qlc.modules.client.dto.request;

import com.qlc.general.enums.NotificationType;
import com.qlc.general.utils.validation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ToggleNotificationRequest {

    @NotNull(message = "{field.not_blank}")
    private Long id;


    @NotNull(message = "{field.not_blank}")
    @EnumValue(enumClass = NotificationType.class)
    @NotBlank(message = "{field.not_blank}")
    private String type;
    private boolean isEnabled = false;

    public ToggleNotificationRequest(Long id, String type, boolean isEnabled) {
        this.id = id;
        this.type = type;
        this.isEnabled = isEnabled;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }
}
