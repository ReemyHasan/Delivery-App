package com.qlc.modules.client.controller;

import com.qlc.modules.client.dto.request.LoginRequest;
import com.qlc.modules.client.dto.request.RegisterRequest;
import com.qlc.modules.shared.dto.request.ResendOtpRequest;
import com.qlc.modules.shared.dto.request.VerifyOtpRequest;
import com.qlc.modules.client.dto.response.AuthResponse;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.service.AuthService;
import com.qlc.general.constants.RouteConstants;
import com.qlc.general.enums.OtpType;
import com.qlc.general.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.*;


@Slf4j
@RestController
@Validated
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping(RouteConstants.CLientAuth.REGISTER)
    public ResponseEntity<ApiResponse<AuthResponse>> register(@RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                              @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                              @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                              @NotNull
                                                              @Valid
                                                              @RequestBody RegisterRequest request) throws BadRequestException {

        validateHeaders(deviceId, osVersion, screenSize);
        String fingerprint = generateFingerprint(deviceId, osVersion, screenSize, request.getPhoneNumber());
        AuthResponse response = authService.register(request, fingerprint);

        String message = getMessage("register.success");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, message, response));

    }


    @PostMapping(RouteConstants.CLientAuth.VERIFY_OTP)
    public ResponseEntity<ApiResponse<AuthResponse>> verifyOtp(@RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                               @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                               @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                               @Valid @RequestBody VerifyOtpRequest request) throws BadRequestException {


        validateHeaders(deviceId, osVersion, screenSize);
        String username = request.getPhoneNumber();

        Client user = authService.getUserByUsername(username);

        String fingerprint = generateFingerprint(deviceId, osVersion, screenSize, user.getPhoneNumber());

        AuthResponse response = authService.verifyOtp(user, request.getCode(), OtpType.valueOf(request.getType()), fingerprint);

        String message = getMessage("otp.verified_success");
        return ResponseEntity.ok(new ApiResponse<>(true, message, response));
    }

    @PostMapping(RouteConstants.CLientAuth.LOGIN)
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                           @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                           @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                           @Valid @RequestBody LoginRequest request) throws BadRequestException {

        validateHeaders(deviceId, osVersion, screenSize);
        String fingerprint = generateFingerprint(deviceId, osVersion, screenSize, request.getPhoneNumber());

        AuthResponse response = authService.login(request, fingerprint);

        String message = getMessage("login.success");
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(true, message, response));

    }

    @PostMapping(RouteConstants.CLientAuth.LOGOUT)
    public ResponseEntity<ApiResponse<String>> logout(HttpServletRequest request,
                                                      HttpServletResponse response,
                                                      @RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            authService.logout(request, response, token);

        }

        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("logout.success"), null));
    }


    @PostMapping(RouteConstants.CLientAuth.RESEND_VERIFY_OTP)
    public ResponseEntity<ApiResponse<Void>> resendVerificationCode(@RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                                    @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                                    @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                                    @Valid @RequestBody ResendOtpRequest request
    ) throws BadRequestException {

        validateHeaders(deviceId, osVersion, screenSize);
        String username = request.getPhoneNumber();

        Client user = authService.getUserByUsername(username);

        String fingerprint = generateFingerprint(deviceId, osVersion, screenSize, user.getPhoneNumber());


        authService.resendCode(username, fingerprint, OtpType.valueOf(request.getType()));

        String message = getMessage("resend_verification_code");


        return ResponseEntity.status(HttpStatus.OK).body(
                new ApiResponse<>(true, message, null)
        );
    }


    @PostMapping(RouteConstants.CLientAuth.UPDATE_FCM_TOKEN)
    public ResponseEntity<ApiResponse<Void>> updateFcmToken(@RequestBody Map<String, String> request,
                                                            @AuthenticationPrincipal Client client) {

        authService.updateFcmToken(request.get("fcm_token"), client);

        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("success_operation"), null));
    }

//    @PostMapping(RouteConstants.CLientAuth.REFRESH_TOKEN)
//    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@RequestHeader("Authorization") String authHeader,
//                                                                  @AuthenticationPrincipal Client client) {
//
//        String refreshToken = authHeader.substring(7);
//        AuthResponse response = authService.refreshToken(refreshToken,client);
//        return ResponseEntity.ok(new ApiResponse<>(true, getMessage(""), response));
//
//
//    }
}

