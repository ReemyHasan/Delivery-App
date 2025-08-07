package com.qlc.infrastructure.middleware.client;

import com.qlc.modules.shared.enums.ClientStatus;
import com.qlc.modules.shared.service.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.qlc.modules.shared.utils.PublicFunctions.getMessage;


@Component
@RequiredArgsConstructor
public class AuthWhitelistGuard implements ClientRequestGuard {

    private final AuthWhitelist authWhitelist;

    @Override
    public void check(AuthUser user, String path) {
        if (!authWhitelist.isWhitelisted(path) && Objects.equals(user.getCurrentStatus(), ClientStatus.PENDING.name())) {
            throw new AccessDeniedException(getMessage("user.not_verified"));
        }

        if (user.getDeletedStatus() != null) {
            throw new AccessDeniedException(getMessage("unauthorized"));
        }

    }
}