package com.qlc.infrastructure.middleware.client;

import com.qlc.modules.shared.constants.RouteConstants;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuthWhitelist {
    public final List<String> allowedPaths = List.of(
            RouteConstants.CLientAuth.LOGIN,
            RouteConstants.CLientAuth.REGISTER,
            RouteConstants.CLientAuth.VERIFY_OTP,
            RouteConstants.CLientAuth.RESEND_VERIFY_OTP,
            RouteConstants.CLientAuth.REQUEST_RESET_PASSWORD,
            RouteConstants.CLientAuth.VERIFY_RESET_PASSWORD,
            RouteConstants.StaticData.ROOT,

            "/media"
    );

    public boolean isWhitelisted(String path) {
        return allowedPaths.stream().anyMatch(path::startsWith);
    }
}