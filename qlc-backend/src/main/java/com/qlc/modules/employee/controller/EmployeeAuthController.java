package com.qlc.modules.employee.controller;

import com.qlc.general.constants.RouteConstants;
import com.qlc.general.enums.OtpType;
import com.qlc.general.response.ApiResponse;
import com.qlc.modules.employee.dto.request.EmployeeLoginRequest;
import com.qlc.modules.employee.dto.response.EmployeeAuthResponse;
import com.qlc.modules.employee.model.Employee;
import com.qlc.modules.employee.service.EmployeeAuthService;
import com.qlc.modules.shared.dto.request.ResendOtpRequest;
import com.qlc.modules.shared.dto.request.VerifyOtpRequest;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static com.qlc.general.utils.PublicFunctions.generateFingerprint;
import static com.qlc.general.utils.PublicFunctions.getMessage;
import static com.qlc.general.utils.PublicFunctions.validateHeaders;

@RestController
@Validated
public class EmployeeAuthController {

    private final EmployeeAuthService authService;

    public EmployeeAuthController(EmployeeAuthService authService) {
        this.authService = authService;
    }


    @PostMapping(RouteConstants.EmployeeAuth.VERIFY_OTP)
    public ResponseEntity<ApiResponse<EmployeeAuthResponse>> verifyOtp(@RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                                       @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                                       @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                                       @Valid @RequestBody VerifyOtpRequest request)  throws BadRequestException {


        validateHeaders(deviceId, osVersion, screenSize);
        String username = request.getPhoneNumber();

        Employee user = authService.getUserByUsername(username);

        String fingerprint = generateFingerprint(deviceId, osVersion, screenSize, user.getPhoneNumber());

        EmployeeAuthResponse response = authService.verifyOtp(user, request.getCode(), OtpType.valueOf(request.getType()),fingerprint);

        String message = getMessage("otp.verified_success");
        return ResponseEntity.ok(new ApiResponse<>(true, message, response));
    }

    @PostMapping(RouteConstants.EmployeeAuth.LOGIN)
    public ResponseEntity<ApiResponse<EmployeeAuthResponse>> login( @RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                            @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                            @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                            @Valid @RequestBody EmployeeLoginRequest request) throws BadRequestException {

        validateHeaders(deviceId, osVersion, screenSize);
        String fingerprint = generateFingerprint(deviceId, osVersion, screenSize, request.getPhoneNumber());

        EmployeeAuthResponse response = authService.login(request,fingerprint);

        String message = getMessage("login.success");
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(true, message, response));

    }

    @PostMapping(RouteConstants.EmployeeAuth.LOGOUT)
    public ResponseEntity<ApiResponse<String>> logout(@RequestHeader("Authorization") String authHeader,
                                                      @RequestHeader("Refresh-Token") String refreshToken) {
        String token = authHeader.substring(7);
        authService.logout(token, refreshToken);

        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("logout.success"), null));
    }


    @PostMapping(RouteConstants.EmployeeAuth.RESEND_VERIFY_OTP)
    public ResponseEntity<ApiResponse<Void>> resendVerificationCode( @RequestHeader(name = "X-Device-Id", required = true) String deviceId,
                                                                     @RequestHeader(name = "X-OS-Version", required = true) String osVersion,
                                                                     @RequestHeader(name = "X-Screen-Size", required = true) String screenSize,
                                                                     @Valid @RequestBody ResendOtpRequest request
    ) throws BadRequestException {

        validateHeaders(deviceId, osVersion, screenSize);
        String username = request.getPhoneNumber();

        Employee user = authService.getUserByUsername(username);

        String fingerprint = generateFingerprint(deviceId, osVersion, screenSize, user.getPhoneNumber());


        authService.resendCode(username,fingerprint, OtpType.valueOf(request.getType()));

        String message = getMessage("resend_verification_code");


        return ResponseEntity.status(HttpStatus.OK).body(
                new ApiResponse<>(true, message, null)
        );
    }


    @PostMapping(RouteConstants.EmployeeAuth.UPDATE_FCM_TOKEN)
    public ResponseEntity<ApiResponse<Void>> updateFcmToken(@RequestBody Map<String, String> request,
                                                            @AuthenticationPrincipal Employee employee) {
        authService.updateFcmToken(request.get("fcm_token") , employee);


        return ResponseEntity.ok(new ApiResponse<>(true, getMessage("success_operation"), null));
    }

    @PostMapping(RouteConstants.EmployeeAuth.REFRESH_TOKEN)
    public ResponseEntity<ApiResponse<EmployeeAuthResponse>> refreshToken(@RequestHeader("Refresh-Token") String refreshToken) {

        EmployeeAuthResponse response = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(new ApiResponse<>(true, getMessage(""), response));


    }
}
