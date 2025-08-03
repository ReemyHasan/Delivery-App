package com.qlc.modules.client.controller;

import com.qlc.modules.client.dto.request.*;
import com.qlc.modules.client.dto.response.AuthResponse;
import com.qlc.modules.client.service.PasswordService;
import com.qlc.modules.shared.constants.RouteConstants;
import com.qlc.modules.shared.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import static com.qlc.modules.shared.utils.PublicFunctions.*;
import static com.qlc.modules.shared.utils.PublicFunctions.isBlank;

@RestController
@RequiredArgsConstructor
@Validated
public class PasswordController {

    private final PasswordService passwordService;


    @PostMapping(RouteConstants.CLientAuth.CHANGE_PASSWORD)
    public ResponseEntity<ApiResponse<Void>> changePassword(
                                                            @Valid @RequestBody ChangePasswordRequest request,
                                                            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");

        passwordService.changePassword(request, token);

        String message = getMessage("password.changed");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }



    // 📱 Step 1: Send OTP to user's phone
    @PostMapping(RouteConstants.CLientAuth.REQUEST_RESET_PASSWORD)
    public ResponseEntity<ApiResponse<Void>> requestPasswordReset(@Valid @RequestBody PasswordResetRequestRequest request) {
        passwordService.requestPasswordReset(request.getPhoneNumber());

        String message = getMessage("send.reset_code");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }

    // ✅ Step 2: Verify OTP and get a reset token
    @PostMapping(RouteConstants.CLientAuth.VERIFY_RESET_PASSWORD)
    public ResponseEntity<ApiResponse<AuthResponse>> verifyResetCode( @RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                                      @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                                      @RequestHeader(name = "X-User-Agent", required = true) String userAgent,
                                                                      @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                                      @Valid @RequestBody VerifyResetCodeRequest request) throws BadRequestException {

        validateHeaders(deviceId, osVersion, userAgent, screenSize);
        String fingerprint = generateFingerprint(deviceId, osVersion, userAgent, screenSize, request.getPhoneNumber());

        AuthResponse resetToken = passwordService.verifyOtpAndGenerateResetToken(request.getPhoneNumber(), request.getCode(), fingerprint);

        String message = getMessage("otp.verified_success");

        return ResponseEntity.ok(new ApiResponse<>(true, message, resetToken));

    }

    // 🔐 Step 3: Reset password using the reset token
    @PostMapping(RouteConstants.CLientAuth.RESET_PASSWORD)
    public ResponseEntity<ApiResponse<Void>> resetPassword(@RequestHeader("Authorization") String authHeader,
                                                           @Valid @RequestBody ResetPasswordRequest request) {
        String token = authHeader.replace("Bearer ", "");
        passwordService.resetPassword(token, request.getNewPassword(), request.getNewPasswordConfirmation());


        String message = getMessage("password.changed");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }
}
