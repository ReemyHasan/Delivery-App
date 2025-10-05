package com.employee.modules.shared.service;

import com.employee.general.enums.Language;
import com.employee.general.enums.UserType;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;

public interface AuthUser extends UserDetails {
    Long getId();
    UserType getType();
    String getCurrentStatus();
    LocalDateTime getDeletedStatus();
    Boolean getCompleteProfile();
    Boolean getPhoneVerified();
    Language getPreferLanguage();
    String getProfileReviewCurrentStatus();

    String getUserDeviceFingerPrint();
}