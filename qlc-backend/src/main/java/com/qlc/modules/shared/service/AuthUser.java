package com.qlc.modules.shared.service;

import com.qlc.general.enums.Language;
import com.qlc.general.enums.UserType;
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