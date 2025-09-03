package com.qlc.modules.client.mapper;

import com.qlc.modules.client.dto.request.ToggleNotificationRequest;
import com.qlc.modules.client.dto.response.NotificationPreferenceDTO;
import com.qlc.modules.shared.model.NotificationPreference;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class NotificationPreferenceMapper {

    public static NotificationPreferenceDTO toDto(NotificationPreference notificationPreference) {
        return new NotificationPreferenceDTO(
                notificationPreference.getId(),
                notificationPreference.getNotificationType(),
                notificationPreference.isEnabled()
        );
    }

    public static NotificationPreferenceDTO toDto(ToggleNotificationRequest request) {
        return new NotificationPreferenceDTO(
                request.getId(),
                request.getType(),
                request.isEnabled()
        );
    }

    public static NotificationPreference toEntity(NotificationPreferenceDTO dto,Long clientId) {
        return new NotificationPreference(
                dto.getId(),
                clientId,
                dto.getType(),
                dto.isEnabled()

        );
    }
}
