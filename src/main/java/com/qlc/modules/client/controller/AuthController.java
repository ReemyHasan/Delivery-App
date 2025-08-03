package com.qlc.modules.client.controller;

import com.qlc.modules.client.dto.request.LoginRequest;
import com.qlc.modules.client.dto.request.RegisterRequest;
import com.qlc.modules.client.dto.request.VerifyOtpRequest;
import com.qlc.modules.client.dto.response.AuthResponse;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.service.AuthService;
import com.qlc.modules.shared.constants.RouteConstants;
import com.qlc.modules.shared.enums.OtpType;
import com.qlc.modules.shared.enums.UserType;
import com.qlc.modules.shared.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.qlc.modules.shared.utils.PublicFunctions.*;


@RestController
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;

    @PostMapping(RouteConstants.CLientAuth.REGISTER)
    public ResponseEntity<ApiResponse<AuthResponse>> register( @RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                               @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                               @RequestHeader(name = "X-User-Agent", required = true) String userAgent,
                                                               @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                               @NotNull
                                                                      @Valid
                                                                      @RequestBody RegisterRequest request) throws BadRequestException {

        validateHeaders(deviceId, osVersion, userAgent, screenSize);
        String fingerprint = generateFingerprint(deviceId, osVersion, userAgent, screenSize, request.getPhoneNumber());
        AuthResponse response = authService.register(request, fingerprint);

        String message =  getMessage("register.success");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, message, response));

    }


    @PostMapping(RouteConstants.CLientAuth.VERIFY_OTP)
    public ResponseEntity<ApiResponse<Void>> verifyOtp( @RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                        @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                        @RequestHeader(name = "X-User-Agent", required = true) String userAgent,
                                                        @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                        @Valid @RequestBody VerifyOtpRequest request,
                                                        @RequestHeader("Authorization") String authHeader)  throws BadRequestException {


        String token = authHeader.substring(7);

        validateHeaders(deviceId, osVersion, userAgent, screenSize);
        String username = authService.extractUsername(token, UserType.CLIENT);

        Client user = authService.getUserByUsername(username);
        String fingerprint = generateFingerprint(deviceId, osVersion, userAgent, screenSize, user.getPhoneNumber());

        authService.verifyOtp(user, request.getCode(),fingerprint);

        String message = getMessage("otp.verified_success");
        return ResponseEntity.ok(new ApiResponse<>(true, message, null));
    }

    @PostMapping(RouteConstants.CLientAuth.LOGIN)
    public ResponseEntity<ApiResponse<AuthResponse>> login( @RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                            @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                            @RequestHeader(name = "X-User-Agent", required = true) String userAgent,
                                                            @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                            @Valid @RequestBody LoginRequest request) throws BadRequestException {

        validateHeaders(deviceId, osVersion, userAgent, screenSize);
        String fingerprint = generateFingerprint(deviceId, osVersion, userAgent, screenSize, request.getPhoneNumber());

        AuthResponse response = authService.login(request,fingerprint);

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


    @GetMapping(RouteConstants.CLientAuth.RESEND_VERIFY_OTP)
    public ResponseEntity<ApiResponse<Void>> resendVerificationCode( @RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                                     @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                                     @RequestHeader(name = "X-User-Agent", required = true) String userAgent,
                                                                     @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                                     @RequestParam(name = "type", required = true) String type,

                                                                     @RequestHeader("Authorization") String authHeader) throws BadRequestException {
        String token = authHeader.substring(7);

        validateHeaders(deviceId, osVersion, userAgent, screenSize);
        String username = authService.extractUsername(token, UserType.CLIENT);

        Client user = authService.getUserByUsername(username);

        String fingerprint = generateFingerprint(deviceId, osVersion, userAgent, screenSize, user.getPhoneNumber());
        OtpType otpType;
        try {
            otpType = OtpType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException(getMessage("invalid_otp_type")+ ": " + type);
        }

        authService.resendCode(username,fingerprint, otpType);

        String message = getMessage("resend_verification_code");


        return ResponseEntity.status(HttpStatus.OK).body(
                new ApiResponse<>(true, message, null)
        );
    }


}
