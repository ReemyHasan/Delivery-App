package com.qlc.modules.shared.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.qlc.general.enums.NotificationType;
import com.qlc.general.exception.CustomException;
import com.qlc.infrastructure.service.RedisCacheService;
import com.qlc.modules.client.dto.request.ToggleNotificationRequest;
import com.qlc.modules.client.dto.response.NotificationPreferenceDTO;
import com.qlc.modules.client.mapper.NotificationPreferenceMapper;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.shared.model.NotificationPreference;
import com.qlc.modules.shared.repository.NotificationPreferenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationPreferenceService {

    private static final EnumSet<NotificationType> PREFERENCES_TYPES = EnumSet.of(
            NotificationType.OFFER,
            NotificationType.PROMO_AND_DISCOUNT,
            NotificationType.PAYMENT,
            NotificationType.CASHBACK,
            NotificationType.APP_UPDATES,
            NotificationType.NEW_SERVICE,
            NotificationType.NEW_TIP
            );

    @Autowired
    private final RedisCacheService redisCacheService;
    @Autowired
    private NotificationPreferenceRepository notificationPreferenceRepository;
    private static final String Preferences_KEY_PREFIX = "notifications:preferences:";
    private static final int SAVED_DATA_IN_MINUTES = 60;

    public void initializePreferences(Client client) {
        PREFERENCES_TYPES.forEach(notificationType -> {
            NotificationPreference Preference = NotificationPreference.builder()
                    .userId(client.getId())
                    .notificationType(notificationType)
                    .isEnabled(true)
                    .build();
            notificationPreferenceRepository.save(Preference);
        });
    }

    public boolean checkPreferences(Long clientId, NotificationType notificationType){
        // the default value of preferences that is not show in the setting page is true
        if(!PREFERENCES_TYPES.contains(notificationType)){
            return true;
        }
        return notificationPreferenceRepository.findIsEnabledByUserIdAndNotificationType(clientId, notificationType);
    }

    // to get the all users that enabled a type of notification (some types we don't need to check users one by one)
    public List<Long> getEnabled(NotificationType notificationType){
        // if notification type not in preferences
        if(!PREFERENCES_TYPES.contains(notificationType)){
            throw new CustomException("notification type not in preferences.");
        }
        return notificationPreferenceRepository.findByNotificationTypeAndIsEnabledTrue(notificationType)
                .stream()
                .map(NotificationPreference::getUserId)
                .collect(Collectors.toList());
    }

    // to get all preferences for one user
    public List<NotificationPreferenceDTO> getPreferences(Long clientId) {
        List<NotificationPreferenceDTO> preferencesDTO = redisCacheService.get(Preferences_KEY_PREFIX+clientId,new TypeReference<>() {
        });
        if (preferencesDTO != null) return preferencesDTO;

        List<NotificationPreference> preferences = notificationPreferenceRepository.findByUserId(clientId);

        preferencesDTO = preferences.stream()
                    .map(NotificationPreferenceMapper::toDto)
                    .collect(Collectors.toList());

        redisCacheService.put(Preferences_KEY_PREFIX+clientId, preferencesDTO, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));
        return preferencesDTO;

    }

    public NotificationPreferenceDTO togglePreference(ToggleNotificationRequest request) {
        redisCacheService.evict(Preferences_KEY_PREFIX+request.getClientId());
        NotificationPreferenceDTO dto = NotificationPreferenceMapper.toDto(request);
        NotificationPreference preference = NotificationPreferenceMapper.toEntity(dto,request.getClientId());
        return  NotificationPreferenceMapper.toDto(notificationPreferenceRepository.save(preference));
    }
}
