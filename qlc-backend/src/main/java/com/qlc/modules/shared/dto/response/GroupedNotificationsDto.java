package com.qlc.modules.shared.dto.response;

import java.util.List;

public record GroupedNotificationsDto(
        List<NotificationDto> today,
        List<NotificationDto> yesterday,
        List<NotificationDto> earlier
) {}