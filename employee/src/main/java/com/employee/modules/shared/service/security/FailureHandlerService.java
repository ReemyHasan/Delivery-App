package com.employee.modules.shared.service.security;

import com.employee.general.enums.BlockedScope;
import com.employee.general.exception.AttemptLimitExceededException;
import com.employee.modules.shared.service.security.BlockService;
import com.employee.modules.shared.service.security.FailureContext;
import org.springframework.stereotype.Service;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Service
public class FailureHandlerService {


    private final AttemptTrackerService attemptTrackerService;
    private final BlockService blockService;

    public FailureHandlerService(AttemptTrackerService attemptTrackerService, BlockService blockService) {
        this.attemptTrackerService = attemptTrackerService;
        this.blockService = blockService;
    }


    public void handleFailure(String scopeKey, FailureContext context, String message, boolean throwError) {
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

//            if(throwError){
//
//                String remainingAttemptsMsg = getMessage("auth.remaining_attempts");
//
//                String fullMessage = message + " " + getMessage("warning")+": "+ attemptsLeft+ remainingAttemptsMsg;
//                throw new AttemptLimitExceededException(fullMessage, attemptsLeft, false);
//
//            }

        }
    }


    public void resetFailures(String scopeKey) {
        attemptTrackerService.reset(scopeKey);
    }
}
