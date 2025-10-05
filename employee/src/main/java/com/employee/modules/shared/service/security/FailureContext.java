package com.employee.modules.shared.service.security;

import com.employee.general.constants.Constants;

import java.time.Duration;

public enum FailureContext {
    OTP(Constants.OTP_MAX_ATTEMPT, Constants.PERM_BLOCK_ATTEMPTS, Duration.ofMinutes(Constants.TEMP_BLOCK_MINUTES)),
    LOGIN(Constants.LOGIN_MAX_ATTEMPT, Constants.PERM_BLOCK_ATTEMPTS, Duration.ofMinutes(Constants.TEMP_BLOCK_MINUTES)),
    OTP_REQUEST(Constants.OTP_REQUEST_MAX_ATTEMPT, Constants.PERM_BLOCK_ATTEMPTS, Duration.ofMinutes(Constants.TEMP_BLOCK_MINUTES));

    private final int maxAttempts;
    private final int permAttempts;
    private final Duration tempBlockDuration;

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public int getPermAttempts() {
        return permAttempts;
    }

    public Duration getTempBlockDuration() {
        return tempBlockDuration;
    }

    FailureContext(int maxAttempts, int permAttempts, Duration tempBlockDuration) {
        this.maxAttempts = maxAttempts;
        this.permAttempts = permAttempts;
        this.tempBlockDuration = tempBlockDuration;
    }

}