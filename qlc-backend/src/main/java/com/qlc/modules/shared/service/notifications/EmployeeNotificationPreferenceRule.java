package com.qlc.modules.shared.service.notifications;

import com.qlc.general.enums.NotificationType;
import com.qlc.general.enums.UserType;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

@Component
public class EmployeeNotificationPreferenceRule implements NotificationPreferenceRule {
    @Override
    public UserType getUserType() {
        return UserType.EMPLOYEE;
    }

    @Override
    public Set<NotificationType> getSupportedNotificationTypes() {
        return EnumSet.of(
                NotificationType.APP_UPDATES
        );
    }
}