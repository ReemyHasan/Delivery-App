package com.employee.infrastructure.middleware.employee;

import com.employee.general.constants.RouteConstants;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmployeeWhitelist {

    public final List<String> allowedPaths = List.of(
            RouteConstants.EmployeeAuth.LOGIN,
            RouteConstants.EmployeeAuth.VERIFY_OTP,
            RouteConstants.EmployeeAuth.RESEND_VERIFY_OTP,
            RouteConstants.StaticData.ROOT,
            RouteConstants.Payment.ROOT,
            "/media"
    );

    public boolean isWhitelisted(String path) {
        return allowedPaths.stream().anyMatch(path::startsWith);
    }
}
