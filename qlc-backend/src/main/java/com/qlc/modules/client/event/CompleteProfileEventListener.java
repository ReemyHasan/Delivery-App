package com.qlc.modules.client.event;


import com.qlc.general.enums.ActorType;
import com.qlc.general.enums.NotificationFlag;
import com.qlc.general.enums.NotificationType;
import com.qlc.general.enums.UserType;
import com.qlc.infrastructure.service.FirebaseNotificationService;
import com.qlc.modules.shared.dto.response.NotificationDto;
import com.qlc.modules.shared.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;


@Slf4j
@Component
public class CompleteProfileEventListener {


    private final FirebaseNotificationService firebaseNotificationService;
    private final NotificationService notificationService;

    public CompleteProfileEventListener(FirebaseNotificationService firebaseNotificationService, NotificationService notificationService) {
        this.firebaseNotificationService = firebaseNotificationService;
        this.notificationService = notificationService;

    }

    @Async
    @EventListener
    public void handleEvent(CompleteProfileEvent event) {

        Map<String, String> payload = Map.of(
                "flag", NotificationFlag.NORMAL.name(),
                "notification_type", NotificationType.WELCOME.name()
        );

        NotificationDto notificationDto = notificationService.createNotification(event.getClient().getId(), ActorType.CLIENT,
                getMessage("account_setup_successful_title"),getMessage("account_setup_successful_message"), NotificationType.WELCOME);
        firebaseNotificationService.sendNotification(payload, notificationDto.title(), notificationDto.message(), event.getFcmToken());
    }
}
