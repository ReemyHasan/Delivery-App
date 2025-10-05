package com.employee.modules.shared.dto.response;

import com.employee.modules.shared.dto.response.NotificationDto;

import java.util.List;

public record GroupedNotificationsDto(
        List<NotificationDto> today,
        List<NotificationDto> yesterday,
        List<NotificationDto> earlier
) {}