package com.employee.modules.shared.service.notifications;

import com.employee.general.enums.NotificationType;
import com.employee.general.enums.UserType;
import com.employee.modules.shared.service.notifications.NotificationPreferenceRule;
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