package com.employee.modules.employee.service;

import com.employee.general.enums.UserType;
import com.employee.general.exception.CustomException;
import com.employee.infrastructure.service.JwtService;
import com.employee.modules.employee.dto.request.ChangePasswordRequest;
import com.employee.modules.employee.model.Employee;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Service
public class EmployeePasswordService {

    private final EmployeeDetailsService employeeDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService; // Service that generates token

    public EmployeePasswordService(EmployeeDetailsService employeeDetailsService, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.employeeDetailsService = employeeDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }


    public void changePassword(ChangePasswordRequest request, Employee employee) {

        if (!passwordEncoder.matches(request.getOldPassword(), employee.getPassword())) {
            throw new CustomException(getMessage("old_password_incorrect"));
        }

        employee.setPassword(passwordEncoder.encode(request.getNewPassword()));
        employeeDetailsService.save(employee);
    }

    public void resetPassword(String token, String newPassword) {
        if (!jwtService.hasResetPasswordFlag(token, UserType.EMPLOYEE)) {
            throw new CustomException(getMessage("reset.not.allowed"));
        }
        String phoneNumber = jwtService.extractPhoneNumber(token, UserType.EMPLOYEE);
        Employee employee = employeeDetailsService.findByPhoneNumber(phoneNumber);
        employee.setPassword(passwordEncoder.encode(newPassword));
        employeeDetailsService.save(employee);
    }
}
