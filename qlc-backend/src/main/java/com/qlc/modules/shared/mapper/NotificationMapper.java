package com.qlc.modules.shared.mapper;

import com.qlc.modules.shared.dto.response.NotificationDto;
import com.qlc.modules.shared.model.Notification;

public class NotificationMapper {
    public static NotificationDto toDto(Notification entity) {
        return new NotificationDto(
                entity.getId(),
                entity.getTitle(),
                entity.getMessage(),
                entity.getNotificationType(),
//                entity.isRead(),
                entity.getCreatedAt()
        );
    }
}