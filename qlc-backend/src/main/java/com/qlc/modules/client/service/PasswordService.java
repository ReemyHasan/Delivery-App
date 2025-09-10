package com.qlc.modules.client.service;


import com.qlc.general.exception.CustomException;
import com.qlc.infrastructure.service.JwtService;
import com.qlc.infrastructure.service.SmsService;
import com.qlc.modules.client.dto.request.ChangePasswordRequest;
import com.qlc.modules.client.dto.response.AuthResponse;
import com.qlc.modules.client.model.Client;
import com.qlc.general.enums.OtpType;
import com.qlc.general.enums.UserType;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class PasswordService {
    private final ClientDetailsService clientDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService; // Service that generates token

    public PasswordService(ClientDetailsService clientDetailsService, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.clientDetailsService = clientDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public void changePassword(ChangePasswordRequest request, Client client) {
//        String phoneNumber = jwtService.extractPhoneNumber(token, UserType.CLIENT);
//        Client client = clientDetailsService.findByPhoneNumber(phoneNumber);


        if (!passwordEncoder.matches(request.getOldPassword(), client.getPassword())) {
            throw new CustomException(getMessage("old_password_incorrect"));
        }

        client.setPassword(passwordEncoder.encode(request.getNewPassword()));
        clientDetailsService.save(client);
    }


    public void resetPassword(String token, String newPassword) {
        if (!jwtService.hasResetPasswordFlag(token, UserType.CLIENT)) {
            throw new CustomException(getMessage("reset.not.allowed"));
        }
        String phoneNumber = jwtService.extractPhoneNumber(token, UserType.CLIENT);
        Client client = clientDetailsService.findByPhoneNumber(phoneNumber);
        client.setPassword(passwordEncoder.encode(newPassword));
        clientDetailsService.save(client);
    }
}
