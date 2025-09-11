package com.qlc.modules.client.dto.response;

import com.qlc.general.enums.NotificationType;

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

    public void setId(Long id) {
        this.id = id;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }
}
