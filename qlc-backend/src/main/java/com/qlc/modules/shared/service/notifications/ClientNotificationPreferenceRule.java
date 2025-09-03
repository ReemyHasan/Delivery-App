package com.qlc.modules.shared.service.notifications;

import com.qlc.general.enums.NotificationType;
import com.qlc.general.enums.UserType;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

@Component
public class ClientNotificationPreferenceRule implements NotificationPreferenceRule {
    @Override
    public UserType getUserType() {
        return UserType.CLIENT;
    }

    @Override
    public Set<NotificationType> getSupportedNotificationTypes() {
        return EnumSet.of(
                NotificationType.OFFER,
                NotificationType.PROMO_AND_DISCOUNT,
                NotificationType.PAYMENT,
                NotificationType.CASHBACK,
                NotificationType.APP_UPDATES,
                NotificationType.NEW_SERVICE,
                NotificationType.NEW_TIP
        );
    }
}