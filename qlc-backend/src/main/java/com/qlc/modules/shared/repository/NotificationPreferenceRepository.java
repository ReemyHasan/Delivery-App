package com.qlc.modules.shared.repository;

import com.qlc.general.enums.NotificationType;
import com.qlc.modules.shared.model.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationPreferenceRepository  extends JpaRepository<NotificationPreference, Long> {

    boolean findIsEnabledByUserIdAndNotificationType(Long clientId, NotificationType notificationType);

    List<NotificationPreference> findByNotificationTypeAndIsEnabledTrue(NotificationType notificationType);
    List<NotificationPreference> findByUserId(Long clientId);
}
