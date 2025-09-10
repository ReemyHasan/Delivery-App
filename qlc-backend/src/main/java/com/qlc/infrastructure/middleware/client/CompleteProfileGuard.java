package com.qlc.infrastructure.middleware.client;


import com.qlc.general.constants.RouteConstants;
import com.qlc.modules.shared.service.AuthUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component
public class CompleteProfileGuard  implements ClientRequestGuard {

    private final AuthWhitelist authWhitelist;

    private static final List<String> NOT_ALLOWED_PATHS = List.of(
            RouteConstants.CLientAuth.COMPLETE_PROFILE
    );

    public CompleteProfileGuard(AuthWhitelist authWhitelist) {
        this.authWhitelist = authWhitelist;
    }

    @Override
    public void check(AuthUser user, String path) {
        if (!authWhitelist.isWhitelisted(path)) {


            if (!user.getCompleteProfile() && isProtectedRoute(path)) {
                throw new AccessDeniedException(getMessage("profile.not_completed_message"));
            }

            if (NOT_ALLOWED_PATHS.contains(path) && user.getCompleteProfile() ) {
                throw new AccessDeniedException(getMessage("profile.already_completed_message"));
            }

        }
    }

    private boolean isProtectedRoute(String path) {
        List<String> exactMatches = List.of(
                RouteConstants.ClientWarehouse.WAREHOUSES,
                RouteConstants.CLientAuth.UPDATE_PROFILE
        );

        List<String> prefixMatches = List.of(
                RouteConstants.ClientPackage.CREATE
        );

        return exactMatches.contains(path) ||
                prefixMatches.stream().anyMatch(path::startsWith);
    }
}