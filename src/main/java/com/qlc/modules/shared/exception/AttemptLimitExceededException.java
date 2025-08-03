package com.qlc.modules.shared.exception;

public class AttemptLimitExceededException extends RuntimeException {
    private final int attemptsLeft;
    private final boolean blocked;

    public AttemptLimitExceededException(String message, int attemptsLeft, boolean blocked) {
        super(message);
        this.attemptsLeft = attemptsLeft;
        this.blocked = blocked;
    }

    public int getAttemptsLeft() {
        return attemptsLeft;
    }

    public boolean isBlocked() {
        return blocked;
    }
}