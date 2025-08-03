package com.qlc.modules.shared.service;

import com.qlc.modules.shared.enums.UserType;
import org.springframework.security.core.userdetails.UserDetails;

public interface AuthUser extends UserDetails {
    Long getId();
    UserType getType();
    String getCurrentStatus();

    String getUserDeviceFingerPrint();
}