package com.qlc.modules.client.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ToggleAllNotificationRequest {
    private boolean toggleOff;
}
