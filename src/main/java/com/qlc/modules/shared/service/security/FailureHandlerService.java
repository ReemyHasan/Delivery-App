package com.qlc.modules.shared.service.security;

import com.qlc.modules.shared.enums.BlockedScope;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FailureHandlerService {


    private final AttemptTrackerService attemptTrackerService;
    private final BlockService blockService;

    public void handleFailure(String scopeKey, FailureContext context) {
        int attempts = attemptTrackerService.increment(scopeKey);

        if (attempts >= context.getPermAttempts()) {
            blockService.blockPermanently(BlockedScope.DEVICE_FINGERPRINT,scopeKey, "too many failures.");
            attemptTrackerService.reset(scopeKey);
        } else if (attempts >= context.getMaxAttempts()) {
            blockService.blockTemporarily(BlockedScope.DEVICE_FINGERPRINT,scopeKey, "Too many attempts.", context.getTempBlockDuration());
            attemptTrackerService.reset(scopeKey);
        }
    }

    public void resetFailures(String scopeKey) {
        attemptTrackerService.reset(scopeKey);
    }
}
