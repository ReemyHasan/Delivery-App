package com.qlc.infrastructure.middleware.employee;

import com.qlc.modules.employee.model.EmployeeStatus;
import com.qlc.modules.shared.service.AuthUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.qlc.general.utils.PublicFunctions.getMessage;


@Component
public class EmployeeWhitelistGuard implements EmployeeRequestGuard {

    private final EmployeeWhitelist authWhitelist;

    public EmployeeWhitelistGuard(EmployeeWhitelist authWhitelist) {
        this.authWhitelist = authWhitelist;
    }

    @Override
    public void check(AuthUser user, String path) {
        if (!authWhitelist.isWhitelisted(path) && Objects.equals(user.getCurrentStatus(), EmployeeStatus.PENDING.name())) {
            throw new AccessDeniedException(getMessage("user.not_verified"));
        }

        if (user.getDeletedStatus() != null) {
            throw new AccessDeniedException(getMessage("unauthorized"));
        }

    }
}