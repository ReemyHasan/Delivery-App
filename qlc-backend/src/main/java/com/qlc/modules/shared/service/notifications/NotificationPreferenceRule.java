package com.qlc.modules.shared.service.notifications;

import com.qlc.general.enums.NotificationType;
import com.qlc.general.enums.UserType;

import java.util.Set;

public interface NotificationPreferenceRule {
    UserType getUserType();
    Set<NotificationType> getSupportedNotificationTypes();
}