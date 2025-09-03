package com.qlc.modules.client.dto.response;

import com.qlc.general.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NotificationPreferenceDTO {
    private Long id;
    private NotificationType type;
    private boolean isEnabled;
}
