package com.employee.modules.shared.dto.response;

import com.employee.general.enums.NotificationType;

public record NotificationDto(
        Long id,
        String title,
        String message,
        NotificationType notificationType,
        boolean isRead,
        String createdAt
) {}