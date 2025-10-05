package com.employee.modules.client.mapper;

import com.employee.modules.client.dto.response.NotificationPreferenceDTO;
import com.employee.modules.shared.model.NotificationPreference;
import com.employee.modules.shared.service.AuthUser;
import org.springframework.stereotype.Component;

@Component
public class NotificationPreferenceMapper {

    public NotificationPreferenceMapper() {
    }

    public static NotificationPreferenceDTO toDto(NotificationPreference notificationPreference) {
        return new NotificationPreferenceDTO(
                notificationPreference.getId(),
                notificationPreference.getNotificationType(),
                notificationPreference.isEnabled()
        );
    }

    public static NotificationPreference toEntity(NotificationPreferenceDTO dto, AuthUser user) {
        return new NotificationPreference(
                dto.getId(),
                user.getId(),
                user.getType(),
                dto.getType(),
                dto.isEnabled()

        );
    }
}
