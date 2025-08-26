package com.qlc.modules.shared.dto.response;

import java.time.LocalDateTime;

public record NotificationDto(
        Long id,
        String title,
        String message,
        String notificationType,
//        boolean isRead,
        LocalDateTime createdAt
) {}