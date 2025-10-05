package com.employee.modules.shared.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.employee.general.enums.NotificationType;
import com.employee.general.enums.UserType;
import com.employee.general.exception.CustomException;
import com.employee.infrastructure.service.RedisCacheService;
import com.employee.modules.client.dto.response.NotificationPreferenceDTO;
import com.employee.modules.client.mapper.NotificationPreferenceMapper;
import com.employee.modules.shared.model.NotificationPreference;
import com.employee.modules.shared.repository.NotificationPreferenceRepository;
import com.employee.modules.shared.service.notifications.NotificationPreferenceRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.employee.general.utils.PublicFunctions.getMessage;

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

}
