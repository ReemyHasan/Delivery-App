package com.qlc.modules.client.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ToggleAllNotificationRequest {
    @NotNull(message = "{field.not_blank}")
    private Boolean toggleOff;
}
