package com.qlc.infrastructure.middleware.client;

import com.qlc.modules.client.model.ClientStatus;
import com.qlc.modules.shared.service.AuthUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.qlc.general.utils.PublicFunctions.getMessage;


@Component
public class AuthWhitelistGuard implements ClientRequestGuard {

    private final AuthWhitelist authWhitelist;

    public AuthWhitelistGuard(AuthWhitelist authWhitelist) {
        this.authWhitelist = authWhitelist;
    }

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