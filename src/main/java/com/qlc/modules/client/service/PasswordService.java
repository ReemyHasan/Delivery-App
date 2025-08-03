package com.qlc.modules.client.service;


import com.qlc.infrastructure.service.JwtService;
import com.qlc.infrastructure.service.SmsService;
import com.qlc.modules.client.dto.request.ChangePasswordRequest;
import com.qlc.modules.client.dto.response.AuthResponse;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.shared.enums.OtpType;
import com.qlc.modules.shared.enums.UserType;
import com.qlc.modules.shared.repository.OtpRepository;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PasswordService {
    private final ClientDetailsService clientDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final SmsService smsJobService;
    private final OtpRepository otpRepository;
    private final AuthService authService;
    private final JwtService jwtService; // Service that generates token

    public void changePassword(ChangePasswordRequest request, String token) {
        String phoneNumber = jwtService.extractPhoneNumber(token, UserType.CLIENT);
        Client client = clientDetailsService.findByPhoneNumber(phoneNumber);


        client.setPassword(passwordEncoder.encode(request.getNewPassword()));
        clientDetailsService.save(client);
    }


    public void requestPasswordReset(String phoneNumber) {
        Client user = clientDetailsService.findByPhoneNumber(phoneNumber);

//        smsJobService.sendSmsVerificationCode(user.getPhoneNumber(), user.getId());

    }

    public AuthResponse verifyOtpAndGenerateResetToken(String phoneNumber, String code, String fingerprint) throws BadRequestException {

        Client user = clientDetailsService.findByPhoneNumber(phoneNumber);

        authService.verifyOtp(user,code, OtpType.PASSWORD_RESET, fingerprint);
        String token =  jwtService.generateToken(user, false);

        return authService.loginResponse(user, token);
    }

    public void resetPassword(String token, String newPassword, String confirmPassword) {
        String phoneNumber = jwtService.extractPhoneNumber(token, UserType.CLIENT);
        Client user = clientDetailsService.findByPhoneNumber(phoneNumber);


        user.setPassword(passwordEncoder.encode(newPassword));
        clientDetailsService.save(user);
    }
}
