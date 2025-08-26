package com.qlc.modules.packet.event;

import com.qlc.general.enums.NotificationFlag;
import com.qlc.general.enums.NotificationType;
import com.qlc.general.enums.PackageEvent;
import com.qlc.infrastructure.service.FirebaseNotificationService;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Slf4j
@Component
public class PackageEventNotificationListener {

    private final FirebaseNotificationService notificationService;

    public PackageEventNotificationListener(FirebaseNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Async  // ensures async execution
    @EventListener
    public void handlePackageEvent(PackageEventRecordedEvent event) {
        PackageEntity pkg = event.getPkg();
        PackageEvent eventType = event.getEventType();
        PackageHistory history = event.getHistory();

        Map<String, String> payload = Map.of(
                "trackingNumber", pkg.getTrackingNumber(),
                "event", eventType.name(),
                "description", history.getDescription(),
                "metadata", history.getMetadata(),
                "flag", NotificationFlag.PACKAGE_HISTORY.name(),
                "notification_type", NotificationType.PACKAGE_HISTORY.name()

        );

        String message = PackageEventMessage.fromEvent(eventType)
                .map(PackageEventMessage::resolveMessage)
                .orElse(getMessage("package_status_updated"));

        notificationService.sendNotification(payload, eventType.name(), message, event.getFcmToken());
    }
}