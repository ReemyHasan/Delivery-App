package com.qlc.modules.employee.service;

import com.qlc.general.enums.OtpType;
import com.qlc.general.enums.UserType;
import com.qlc.infrastructure.service.JwtService;
import com.qlc.infrastructure.service.SmsService;
import com.qlc.modules.employee.dto.request.ChangePasswordRequest;
import com.qlc.modules.employee.dto.response.EmployeeAuthResponse;
import com.qlc.modules.employee.model.Employee;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeePasswordService {

    private final EmployeeDetailsService employeeDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final SmsService smsJobService;
    private final EmployeeAuthService authService;
    private final JwtService jwtService; // Service that generates token

    public void changePassword(ChangePasswordRequest request, String token) {
        String phoneNumber = jwtService.extractPhoneNumber(token, UserType.EMPLOYEE);
        Employee employee = employeeDetailsService.findByPhoneNumber(phoneNumber);


        employee.setPassword(passwordEncoder.encode(request.getNewPassword()));
        employeeDetailsService.save(employee);
    }


    public void requestPasswordReset(String phoneNumber) {
        Employee user = employeeDetailsService.findByPhoneNumber(phoneNumber);

//        smsJobService.sendSmsVerificationCode(user.getPhoneNumber(), user.getId());

    }

    public EmployeeAuthResponse verifyOtpAndGenerateResetToken(String phoneNumber, String code, String fingerprint) throws BadRequestException {

        Employee user = employeeDetailsService.findByPhoneNumber(phoneNumber);

        authService.verifyOtp(user,code, OtpType.PASSWORD_RESET, fingerprint);
        String token =  jwtService.generateToken(user, false);

        return authService.loginResponse(user, token);
    }

    public void resetPassword(String token, String newPassword, String confirmPassword) {
        String phoneNumber = jwtService.extractPhoneNumber(token, UserType.EMPLOYEE);
        Employee user = employeeDetailsService.findByPhoneNumber(phoneNumber);


        user.setPassword(passwordEncoder.encode(newPassword));
        employeeDetailsService.save(user);
    }
}
