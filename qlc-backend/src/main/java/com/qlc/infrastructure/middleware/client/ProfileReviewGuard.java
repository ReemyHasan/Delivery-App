package com.qlc.infrastructure.middleware.client;

import com.qlc.general.constants.RouteConstants;
import com.qlc.modules.client.model.ProfileReviewStatus;
import com.qlc.modules.shared.service.AuthUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Component
public class ProfileReviewGuard implements ClientRequestGuard {
    @Override
    public void check(AuthUser user, String path) {
        if (Objects.equals(user.getProfileReviewCurrentStatus(), ProfileReviewStatus.REVIEWED_AND_REJECTED.name())
                ) {
            throw new AccessDeniedException(getMessage("verify_your_phone_number"));
        }


    }

//    private boolean isProtectedRoute(String path) {
//        List<String> exactMatches = List.of(
//                RouteConstants.ClientWarehouse.WAREHOUSES,
//                RouteConstants.CLientAuth.UPDATE_PROFILE
//        );
//
//        List<String> prefixMatches = List.of(
//                RouteConstants.ClientPackage.CREATE
//        );
//
//        return exactMatches.contains(path) ||
//                prefixMatches.stream().anyMatch(path::startsWith);
//    }
}
