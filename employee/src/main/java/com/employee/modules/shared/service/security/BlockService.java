package com.employee.modules.shared.service.security;


import com.employee.general.enums.BlockedScope;
import com.employee.general.exception.UserBlockedException;
import com.employee.modules.shared.model.BlockedSource;
import com.employee.modules.shared.repository.BlockedSourceRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Service
public class BlockService {

    private final BlockedSourceRepository blockedSourceRepository;

    public BlockService(BlockedSourceRepository blockedSourceRepository) {
        this.blockedSourceRepository = blockedSourceRepository;
    }

    public void checkBlocked(BlockedScope scope, String scopeKey) {
        if (isBlocked(scope, scopeKey)) {
            throw new UserBlockedException(getMessage("device_or_user_blocked"));
        }
    }

    public void blockTemporarily(BlockedScope scope,String scopeKey, String reason, Duration duration) {
        blockedSourceRepository.save(BlockedSource.builder()
                .scope(scope) // or adapt dynamically
                .value(scopeKey)
                .reason(reason)
                .blockedUntil(LocalDateTime.now().plus(duration))
                .build());
    }

    public void blockPermanently(BlockedScope scope,String scopeKey, String reason) {
        blockedSourceRepository.save(BlockedSource.builder()
                .scope(scope)
                .value(scopeKey)
                .reason(reason)
                .blockedUntil(null)
                .build());
    }

    public boolean isBlocked(BlockedScope scope,String scopeKey) {
        return blockedSourceRepository
                .findTopByScopeAndValueOrderByCreatedAtDesc(scope, scopeKey)
                .map(b -> b.getBlockedUntil() == null || b.getBlockedUntil().isAfter(LocalDateTime.now()))
                .orElse(false);
    }


}
