package com.employee.modules.shared.service.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.employee.general.constants.Constants;
import com.employee.infrastructure.service.RedisCacheService;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class AttemptTrackerService {

    private final RedisCacheService redisCacheService;

    private static final Duration ATTEMPT_EXPIRY = Duration.ofMinutes(Constants.ATTEMPT_EXPIRY);

    public AttemptTrackerService(RedisCacheService redisCacheService) {
        this.redisCacheService = redisCacheService;
    }

    public int increment(String key) {
        Integer count = redisCacheService.get(key, new TypeReference<Integer>() {});
        int newCount = (count == null) ? 1 : count + 1;
        redisCacheService.put(key, newCount, ATTEMPT_EXPIRY);
        return newCount;
    }

    public void reset(String key) {
        redisCacheService.evict(key);
    }

    public int getAttempts(String key) {
        Integer count = redisCacheService.get(key, new TypeReference<Integer>() {});
        return count == null ? 0 : count;
    }

}
