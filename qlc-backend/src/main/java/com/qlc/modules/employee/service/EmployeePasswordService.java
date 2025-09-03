package com.qlc.modules.employee.service;

import com.qlc.general.enums.OtpType;
import com.qlc.general.enums.UserType;
import com.qlc.general.exception.CustomException;
import com.qlc.infrastructure.service.JwtService;
import com.qlc.modules.employee.dto.request.ChangePasswordRequest;
import com.qlc.modules.employee.dto.response.EmployeeAuthResponse;
import com.qlc.modules.employee.model.Employee;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
@RequiredArgsConstructor
public class EmployeePasswordService {

    private final EmployeeDetailsService employeeDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeAuthService authService;
    private final JwtService jwtService; // Service that generates token


    public void changePassword(ChangePasswordRequest request, Employee employee) {

        if (!passwordEncoder.matches(request.getOldPassword(), employee.getPassword())) {
            throw new CustomException(getMessage("old_password_incorrect"));
        }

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

    public void resetPassword(Employee employee, String newPassword) {

        employee.setPassword(passwordEncoder.encode(newPassword));
        employeeDetailsService.save(employee);
    }
}
