package com.qlc.modules.shared.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.qlc.general.enums.NotificationType;
import com.qlc.general.enums.UserType;
import com.qlc.general.exception.CustomException;
import com.qlc.infrastructure.service.RedisCacheService;
import com.qlc.modules.client.dto.request.ToggleAllNotificationRequest;
import com.qlc.modules.client.dto.request.ToggleNotificationRequest;
import com.qlc.modules.client.dto.response.NotificationPreferenceDTO;
import com.qlc.modules.client.mapper.NotificationPreferenceMapper;
import com.qlc.modules.shared.model.NotificationPreference;
import com.qlc.modules.shared.repository.NotificationPreferenceRepository;
import com.qlc.modules.shared.service.notifications.NotificationPreferenceRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class NotificationPreferenceService {


    @Autowired
    private final RedisCacheService redisCacheService;
    @Autowired
    private NotificationPreferenceRepository notificationPreferenceRepository;
    private static final String Preferences_KEY_PREFIX = "notifications:preferences:";
    private static final int SAVED_DATA_IN_MINUTES = 60;

    private final List<NotificationPreferenceRule> preferenceRules;

    public NotificationPreferenceService(RedisCacheService redisCacheService, List<NotificationPreferenceRule> preferenceRules) {
        this.redisCacheService = redisCacheService;
        this.preferenceRules = preferenceRules;
    }

    private Set<NotificationType> getAllowedTypesFor(UserType userType) {
        return preferenceRules.stream()
                .filter(rule -> rule.getUserType() == userType)
                .findFirst()
                .map(NotificationPreferenceRule::getSupportedNotificationTypes)
                .orElse(Collections.emptySet());
    }

    public void initializePreferences(AuthUser user) {
        Set<NotificationType> allowedTypes = getAllowedTypesFor(user.getType());
        allowedTypes.forEach(type -> {
            NotificationPreference preference = NotificationPreference.builder()
                    .actorId(user.getId())
                    .actorType(user.getType())
                    .notificationType(type)
                    .isEnabled(true)
                    .build();
            notificationPreferenceRepository.save(preference);
        });
    }

    public boolean checkPreferences(AuthUser user, NotificationType notificationType){
        Boolean preference = redisCacheService.get(Preferences_KEY_PREFIX+user.getType()+":"+user.getId()+":"+notificationType.name(),new TypeReference<>() {
        });
        if (preference != null) return preference;
        Set<NotificationType> allowedTypes = getAllowedTypesFor(user.getType());
        if (!allowedTypes.contains(notificationType)) {
            redisCacheService.put(Preferences_KEY_PREFIX+user.getType()+":"+user.getId()+notificationType.name(), true, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));
            return true;
        }
        preference = notificationPreferenceRepository.findIsEnabledByActorIdAndNotificationTypeAndActorType(user.getId(), notificationType, user.getType());
        redisCacheService.put(Preferences_KEY_PREFIX+user.getType()+":"+user.getId()+":"+notificationType.name(), preference, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));
        return preference;
    }

    public List<Long> getEnabled(NotificationType notificationType, UserType userType){
        Set<NotificationType> allowedTypes = getAllowedTypesFor(userType);
        if (!allowedTypes.contains(notificationType)) {
            throw new CustomException(getMessage("notification_type_not_in_preferences"));
        }
        return notificationPreferenceRepository.findByNotificationTypeAndIsEnabledTrueAndActorType(notificationType, UserType.CLIENT)
                .stream()
                .map(NotificationPreference::getActorId)
                .collect(Collectors.toList());
    }

    // to get all preferences for one user
    public List<NotificationPreferenceDTO> getPreferences(AuthUser user) {
        List<NotificationPreferenceDTO> preferencesDTO = redisCacheService.get(Preferences_KEY_PREFIX+user.getType()+":"+user.getId(),new TypeReference<>() {
        });
        if (preferencesDTO != null) return preferencesDTO;

        List<NotificationPreference> preferences = notificationPreferenceRepository.findByActorIdAndActorType(user.getId(), user.getType());

        preferencesDTO = preferences.stream()
                    .map(NotificationPreferenceMapper::toDto)
                    .collect(Collectors.toList());

        redisCacheService.put(Preferences_KEY_PREFIX+user.getType()+":"+user.getId(), preferencesDTO, Duration.ofMinutes(SAVED_DATA_IN_MINUTES));
        return preferencesDTO;

    }


    private Long findExistingPreferenceId(String cacheKey, String type, AuthUser user) {
        List<NotificationPreferenceDTO> cachedPreferences = redisCacheService.get(cacheKey, new TypeReference<>() {});
        if (cachedPreferences != null) {
            return cachedPreferences.stream()
                    .filter(p -> p.getType().name().equals(type))
                    .map(NotificationPreferenceDTO::getId)
                    .findFirst()
                    .orElseGet(() -> findIdInDb(type, user));
        }
        return findIdInDb(type, user);
    }

    private Long findIdInDb(String type, AuthUser user) {
        return notificationPreferenceRepository
                .findByActorIdAndActorTypeAndNotificationType(
                        user.getId(),
                        user.getType(),
                        NotificationType.valueOf(type)
                )
                .map(NotificationPreference::getId)
                .orElse(null);
    }

    public NotificationPreferenceDTO togglePreference(ToggleNotificationRequest request, AuthUser user) {
        String cacheKey = Preferences_KEY_PREFIX + user.getType() + ":" + user.getId();
        redisCacheService.evict(cacheKey);
        redisCacheService.evict(cacheKey + ":" + request.getType());

        Long existingId = findExistingPreferenceId(cacheKey, request.getType(), user);

        NotificationPreferenceDTO dto =new NotificationPreferenceDTO(
                existingId,
                NotificationType.valueOf(request.getType()),
                request.isEnabled()
        );

        NotificationPreference preference = NotificationPreferenceMapper.toEntity(dto, user);
        NotificationPreference saved = notificationPreferenceRepository.save(preference);

        return NotificationPreferenceMapper.toDto(saved);
    }

    public List<NotificationPreferenceDTO> toggleAllNotifications(ToggleAllNotificationRequest request, AuthUser user) {
        List<NotificationPreference> preferences = notificationPreferenceRepository.findByActorIdAndActorType(user.getId(), user.getType());

        preferences.forEach(preference -> {
            preference.setEnabled(!request.getToggleOff());
            notificationPreferenceRepository.save(preference);
        });
        redisCacheService.evict(Preferences_KEY_PREFIX+user.getType()+":"+user.getId());
        return getPreferences(user);
    }
}
