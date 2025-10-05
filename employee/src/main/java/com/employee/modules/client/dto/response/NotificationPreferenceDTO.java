package com.employee.modules.client.dto.response;

import com.employee.general.enums.NotificationType;

public class NotificationPreferenceDTO {
    private Long id;
    private NotificationType type;
    private boolean isEnabled;

    public NotificationPreferenceDTO(Long id, NotificationType type, boolean isEnabled) {
        this.id = id;
        this.type = type;
        this.isEnabled = isEnabled;
    }

    public Long getId() {
        return id;
    }

    public NotificationType getType() {
        return type;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

}
