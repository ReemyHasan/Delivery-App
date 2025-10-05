package com.employee.modules.shared.mapper;

import com.employee.modules.shared.dto.response.NotificationDto;
import com.employee.modules.shared.model.Notification;

import static com.employee.general.utils.PublicFunctions.humanReadableTime;

public class NotificationMapper {
    public static NotificationDto toDto(Notification entity) {
        return new NotificationDto(
                entity.getId(),
                entity.getTitle(),
                entity.getMessage(),
                entity.getNotificationType(),
                entity.isRead(),
                humanReadableTime(entity.getCreatedAt())
        );
    }
}