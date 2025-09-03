package com.qlc.infrastructure.middleware.client;

import com.qlc.general.constants.RouteConstants;
import com.qlc.modules.shared.service.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component
@RequiredArgsConstructor
public class IsPhoneVerifiedGuard  implements ClientRequestGuard {

    @Override
    public void check(AuthUser user, String path) {
            if (!user.getPhoneVerified() && isProtectedRoute(path)) {
                throw new AccessDeniedException(getMessage("verify_your_phone_number"));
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