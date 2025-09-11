package com.qlc.modules.client.controller;

import com.qlc.modules.client.dto.request.*;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.service.PasswordService;
import com.qlc.general.constants.RouteConstants;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.shared.dto.request.ResetPasswordRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@RestController
@Validated
public class PasswordController {

    private final PasswordService passwordService;

    public PasswordController(PasswordService passwordService) {
        this.passwordService = passwordService;
    }


    @PostMapping(RouteConstants.CLientAuth.CHANGE_PASSWORD)
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal Client client) {
        passwordService.changePassword(request, client);

        String message = getMessage("password.changed");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }

    @PostMapping(RouteConstants.CLientAuth.RESET_PASSWORD)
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
