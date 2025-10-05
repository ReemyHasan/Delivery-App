package com.employee.infrastructure.middleware.employee;


import com.employee.general.enums.BlockedScope;
import com.employee.general.exception.UserBlockedException;
import com.employee.modules.employee.model.EmployeeStatus;
import com.employee.modules.shared.service.AuthUser;
import com.employee.modules.shared.service.security.BlockService;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Component
public class EmployeeBlockedGuard implements EmployeeRequestGuard {

    private final BlockService blockService;

    public EmployeeBlockedGuard(BlockService blockService) {
        this.blockService = blockService;
    }

    @Override
    public void check(AuthUser user, String path) {
        boolean blocked = blockService
                .isBlocked(BlockedScope.DEVICE_FINGERPRINT, user.getUserDeviceFingerPrint());

        if (blocked) {
            throw new UserBlockedException(getMessage("user.banned"));

        }

        if (Objects.equals(user.getCurrentStatus(), EmployeeStatus.BLOCKED.name())) {
            throw new UserBlockedException(getMessage("user.banned"));
        }

        if (Objects.equals(user.getCurrentStatus(), EmployeeStatus.INACTIVE.name())) {
            throw new UserBlockedException(getMessage("user.inactive_account"));
        }

    }
}