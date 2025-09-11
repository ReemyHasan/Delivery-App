package com.qlc.modules.client.dto.request;

import jakarta.validation.constraints.NotNull;

public class ToggleAllNotificationRequest {
    @NotNull(message = "{field.not_blank}")
    private Boolean toggleOff;

    public ToggleAllNotificationRequest(Boolean toggleOff) {
        this.toggleOff = toggleOff;
    }

    public Boolean getToggleOff() {
        return toggleOff;
    }

    public void setToggleOff(Boolean toggleOff) {
        this.toggleOff = toggleOff;
    }
}
