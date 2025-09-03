package com.qlc.modules.client.dto.request;

import com.qlc.general.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ToggleNotificationRequest {
    private Long id;
    private Long clientId;
    private NotificationType type;
    private boolean isEnabled;
}
