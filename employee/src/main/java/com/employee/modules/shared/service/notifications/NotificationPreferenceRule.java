package com.employee.modules.shared.service.notifications;

import com.employee.general.enums.NotificationType;
import com.employee.general.enums.UserType;

import java.util.Set;

public interface NotificationPreferenceRule {
    UserType getUserType();
    Set<NotificationType> getSupportedNotificationTypes();
}