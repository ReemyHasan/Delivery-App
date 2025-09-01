package com.qlc.modules.shared.service.security;

import com.qlc.general.enums.BlockedScope;
import com.qlc.general.exception.AttemptLimitExceededException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
@RequiredArgsConstructor
public class FailureHandlerService {


    private final AttemptTrackerService attemptTrackerService;
    private final BlockService blockService;

    public void handleFailure(String scopeKey, FailureContext context, String message) {
        int attempts = attemptTrackerService.increment(scopeKey);

        if (attempts >= context.getPermAttempts()) {
            blockService.blockPermanently(BlockedScope.DEVICE_FINGERPRINT, scopeKey,
                    getMessage("auth.permanent_block"));
            attemptTrackerService.reset(scopeKey);
            throw new AttemptLimitExceededException(getMessage("auth.permanently_blocked"), 0, true);
        } else if (attempts >= context.getMaxAttempts()) {
            blockService.blockTemporarily(BlockedScope.DEVICE_FINGERPRINT, scopeKey,
                    getMessage("auth.temp_block"), context.getTempBlockDuration());
            attemptTrackerService.reset(scopeKey);
            throw new AttemptLimitExceededException(getMessage("auth.temporarily_blocked"), 0, true);
        } else {
            int attemptsLeft = context.getMaxAttempts() - attempts;

            if (attemptsLeft == context.getMaxAttempts() - 1)
            {
                return;
            }

            String remainingAttemptsMsg = getMessage("auth.remaining_attempts");

            String fullMessage = message + " " + getMessage("warning")+": "+ attemptsLeft+ remainingAttemptsMsg;
            throw new AttemptLimitExceededException(fullMessage, attemptsLeft, false);

        }
    }

    public void handleFailure(String scopeKey, FailureContext context, Boolean throwError) {
        int attempts = attemptTrackerService.increment(scopeKey);

        if (attempts >= context.getPermAttempts()) {
            blockService.blockPermanently(BlockedScope.DEVICE_FINGERPRINT, scopeKey,
                    getMessage("auth.permanent_block"));
            attemptTrackerService.reset(scopeKey);
            throw new AttemptLimitExceededException(getMessage("auth.permanently_blocked"), 0, true);
        } else if (attempts >= context.getMaxAttempts()) {
            blockService.blockTemporarily(BlockedScope.DEVICE_FINGERPRINT, scopeKey,
                    getMessage("auth.temp_block"), context.getTempBlockDuration());
            attemptTrackerService.reset(scopeKey);
            throw new AttemptLimitExceededException(getMessage("auth.temporarily_blocked"), 0, true);
        } else {
            int attemptsLeft = context.getMaxAttempts() - attempts;

            if (attemptsLeft == context.getMaxAttempts() - 1)
            {
                return;
            }

            if(throwError){

                String remainingAttemptsMsg = getMessage("auth.remaining_attempts");

                String fullMessage = getMessage("warning")+": "+ attemptsLeft+ remainingAttemptsMsg;
                throw new AttemptLimitExceededException(fullMessage, attemptsLeft, false);

            }

        }
    }


    public void handleFailure(String scopeKey, FailureContext context) {
        int attempts = attemptTrackerService.increment(scopeKey);

        if (attempts >= context.getPermAttempts()) {
            blockService.blockPermanently(BlockedScope.DEVICE_FINGERPRINT, scopeKey,
                    getMessage("auth.permanent_block"));
            attemptTrackerService.reset(scopeKey);
            throw new AttemptLimitExceededException(getMessage("auth.permanently_blocked"), 0, true);
        } else if (attempts >= context.getMaxAttempts()) {
            blockService.blockTemporarily(BlockedScope.DEVICE_FINGERPRINT, scopeKey,
                    getMessage("auth.temp_block"), context.getTempBlockDuration());
            attemptTrackerService.reset(scopeKey);
            throw new AttemptLimitExceededException(getMessage("auth.temporarily_blocked"), 0, true);
        }
    }

    public void resetFailures(String scopeKey) {
        attemptTrackerService.reset(scopeKey);
    }
}
