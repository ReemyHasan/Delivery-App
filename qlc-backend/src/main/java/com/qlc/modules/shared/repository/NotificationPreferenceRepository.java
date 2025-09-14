package com.qlc.modules.shared.repository;

import com.qlc.general.enums.NotificationType;
import com.qlc.general.enums.UserType;
import com.qlc.modules.shared.model.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationPreferenceRepository  extends JpaRepository<NotificationPreference, Long> {

    boolean findIsEnabledByActorIdAndNotificationTypeAndActorType(Long actorId, NotificationType notificationType, UserType actorType);

    List<NotificationPreference> findByNotificationTypeAndIsEnabledTrueAndActorType(NotificationType notificationType, UserType actorType);

    List<NotificationPreference> findByActorIdAndActorType(Long actorId, UserType actorType);

    Optional<NotificationPreference> findByActorIdAndActorTypeAndNotificationType(Long actorId, UserType actorType, NotificationType notificationType);

}
