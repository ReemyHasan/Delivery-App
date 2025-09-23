package com.qlc.modules.packet.service.PackageHistory;

import com.qlc.general.enums.ActorType;
import com.qlc.general.enums.NotificationFlag;
import com.qlc.general.enums.NotificationType;
import com.qlc.general.enums.PackageEvent;
import com.qlc.infrastructure.service.FirebaseNotificationService;
import com.qlc.modules.packet.mapper.PackageHistoryMapper;
import com.qlc.modules.packet.model.PackageEntity;
import com.qlc.modules.packet.model.PackageHistory;
import com.qlc.modules.shared.dto.response.NotificationDto;
import com.qlc.modules.shared.service.NotificationService;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component
public class LocationStatusChangeEventHandler implements PackageEventHandler {

    private final PackageHistoryFactory factory;
    private final NotificationService notificationService;
    private final FirebaseNotificationService firebaseNotificationService;

    public LocationStatusChangeEventHandler(PackageHistoryFactory factory, NotificationService notificationService, FirebaseNotificationService firebaseNotificationService) {
        this.factory = factory;
        this.notificationService = notificationService;
        this.firebaseNotificationService = firebaseNotificationService;
    }

    @Override
    public PackageEvent getEventType() {
        return PackageEvent.LOCATION_STATUS_CHANGE;
    }

    @Override
    public PackageHistory handle(PackageEntity pkg, Long actorId, String actorType, Map<String, Object> extraData) {
        Map<String, Object> metadata = new HashMap<>();

        if (extraData != null) {
            metadata.putAll(extraData);
        }
        metadata.put("new_location_status", pkg.getLocationStatus().name());
        if (pkg.getLocationStatus().name().contains("MAIN_HUB")) {

            NotificationDto notificationDto = notificationService.createNotification(pkg.getSender().getId(), ActorType.CLIENT,
                    getMessage("package_location_change"),getMessage(pkg.getLocationStatus().name()), NotificationType.PACKAGE_HISTORY);

            Map<String, String> payload = Map.of(
                    "flag", NotificationFlag.PACKAGE_HISTORY.name(),
                    "notification_type", NotificationType.PACKAGE_HISTORY.name()
            );

            firebaseNotificationService.sendNotification(payload, notificationDto.title(), notificationDto.message(), pkg.getSender().getFcmToken());
        }



        return factory.createHistory(
                pkg,
                getEventType(),
                "package_location_changed_description",
                metadata,
                actorId,
                actorType,
                null,
                null
        );
    }
}
