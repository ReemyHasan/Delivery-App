package com.employee.modules.employee.controller;

import com.employee.general.constants.RouteConstants;
import com.employee.general.response.ApiResponse;
import com.employee.modules.employee.dto.request.ChangePasswordRequest;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.employee.service.EmployeePasswordService;
import com.employee.modules.shared.dto.request.ResetPasswordRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import static com.employee.general.utils.PublicFunctions.getMessage;

@RestController
@Validated
public class EmployeePasswordController {

    private final EmployeePasswordService passwordService;

    public EmployeePasswordController(EmployeePasswordService passwordService) {
        this.passwordService = passwordService;
    }


    @PostMapping(RouteConstants.EmployeeAuth.CHANGE_PASSWORD)
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal Employee employee) {

        passwordService.changePassword(request, employee);

        String message = getMessage("password.changed");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }

    @PostMapping(RouteConstants.EmployeeAuth.RESET_PASSWORD)
    public ResponseEntity<ApiResponse<Void>> resetPassword(@RequestHeader("Authorization") String authHeader,
                                                           @Valid @RequestBody ResetPasswordRequest request) {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            passwordService.resetPassword(token, request.getNewPassword());

        }

        String message = getMessage("password.changed");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }
}
