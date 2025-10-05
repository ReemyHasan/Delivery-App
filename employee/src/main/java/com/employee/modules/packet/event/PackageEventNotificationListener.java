package com.employee.modules.packet.event;

import com.employee.general.enums.ActorType;
import com.employee.general.enums.NotificationFlag;
import com.employee.general.enums.NotificationType;
import com.employee.general.enums.PackageEvent;
import com.employee.infrastructure.service.FirebaseNotificationService;
import com.employee.modules.packet.event.PackageEventMessage;
import com.employee.modules.packet.event.PackageEventRecordedEvent;
import com.employee.modules.packet.model.PackageEntity;
import com.employee.modules.packet.model.PackageHistory;
import com.employee.modules.shared.service.NotificationService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Component
public class PackageEventNotificationListener {

    private final FirebaseNotificationService notificationService;
    private final NotificationService localNotificationService;

    public PackageEventNotificationListener(FirebaseNotificationService notificationService, NotificationService localNotificationService) {
        this.notificationService = notificationService;
        this.localNotificationService = localNotificationService;

    }

    @Async  // ensures async execution
    @EventListener
    public void handlePackageEvent(PackageEventRecordedEvent event) {
        PackageEntity pkg = event.getPkg();
        PackageEvent eventType = event.getEventType();
        PackageHistory history = event.getHistory();

        Map<String, String> payload = Map.of(
                "package id", pkg.getId().toString(),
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

        localNotificationService.createNotification(pkg.getSender().getId(), ActorType.CLIENT,  eventType.name(), history.getDescription(),NotificationType.PACKAGE_HISTORY);

    }
}