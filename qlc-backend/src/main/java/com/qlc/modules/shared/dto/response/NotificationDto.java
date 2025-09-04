package com.qlc.modules.shared.dto.response;

import com.qlc.general.enums.NotificationType;

import java.time.LocalDateTime;

public record NotificationDto(
        Long id,
        String title,
        String message,
        NotificationType notificationType,
//        boolean isRead,
        LocalDateTime createdAt
) {}