package com.employee.modules.shared.event;

import com.employee.general.enums.OTPRelatedType;
import com.employee.general.enums.OtpType;
import com.employee.general.enums.UserType;
import org.springframework.context.ApplicationEvent;

public class OtpRequestEvent extends ApplicationEvent {

    private final String phone;
    private final Long userId;
    private final UserType userType;
    private final String fingerprint;
    private final OtpType otpType;
    private final String message;
    private final boolean throwError;

    private final Long relatedId; // optional
    private final OTPRelatedType relatedType; // optional

    public OtpRequestEvent(Object source, String phone, Long userId, UserType userType,
                           String fingerprint, OtpType otpType, String message, boolean throwError) {
        this(source, phone, userId, userType, fingerprint, otpType, message, throwError, null, null);
    }

    public OtpRequestEvent(Object source, String phone, Long userId, UserType userType,
                           String fingerprint, OtpType otpType, String message, boolean throwError,
                           Long relatedId, OTPRelatedType relatedType) {
        super(source);
        this.phone = phone;
        this.userId = userId;
        this.userType = userType;
        this.fingerprint = fingerprint;
        this.otpType = otpType;
        this.message = message;
        this.throwError = throwError;
        this.relatedId = relatedId;
        this.relatedType = relatedType;
    }

    // Getters
    public String getPhone() { return phone; }
    public Long getUserId() { return userId; }
    public UserType getUserType() { return userType; }
    public String getFingerprint() { return fingerprint; }
    public OtpType getOtpType() { return otpType; }
    public String getMessage() { return message; }
    public boolean isThrowError() { return throwError; }

    public Long getRelatedId() { return relatedId; }
    public OTPRelatedType getRelatedType() { return relatedType; }
}
