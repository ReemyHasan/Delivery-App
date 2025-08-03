package com.qlc.modules.shared.service;

import com.qlc.infrastructure.service.SmsService;
import com.qlc.modules.shared.constants.Constants;
import com.qlc.modules.shared.enums.BlockedScope;
import com.qlc.modules.shared.enums.NotificationChannel;
import com.qlc.modules.shared.enums.OtpType;
import com.qlc.modules.shared.enums.UserType;
import com.qlc.modules.shared.model.Otp;
import com.qlc.modules.shared.repository.OtpRepository;
import com.qlc.modules.shared.service.security.BlockService;
import com.qlc.modules.shared.service.security.FailureContext;
import com.qlc.modules.shared.service.security.FailureHandlerService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static com.qlc.modules.shared.utils.PublicFunctions.getMessage;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpRepository otpRepository;
    private final SmsService smsService;

    private final BlockService blockService;
    private final FailureHandlerService failureHandlerService;

    @Value(Constants.OTP_DEFAULT_EXPIRATION_MINUTES)
    private int otpExpiryMinutes;

    public void sendOtp(String phone, Long userId, UserType userType, String fingerprint, OtpType otpType) {
        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT, fingerprint);

        failureHandlerService.handleFailure(buildOtpRequestKey(fingerprint), FailureContext.OTP_REQUEST);

        LocalDateTime expiresAt = LocalDateTime.ofInstant(
                Instant.now().plus(Duration.ofMinutes(otpExpiryMinutes)),
                ZoneId.systemDefault() // or use ZoneOffset.UTC if you want UTC
        );

        String code = generateOtpCode();
        Otp otp = Otp.builder()
                .code(code)
                .phone(phone)
                .userId(userId)
                .userType(userType)
                .channel(NotificationChannel.SMS)
                .type(otpType)
                .expiresAt(expiresAt)
                .build();

        otpRepository.save(otp);
        smsService.sendOtp(phone, code); // your custom SMS sender
    }

    public void verifyOtp(String phone, String code, String fingerprint) throws BadRequestException {
        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT, fingerprint);

        Optional<Otp> optionalOtp = otpRepository.findTopByPhoneAndIsUsedFalseOrderByCreatedAtDesc(phone);
        if (optionalOtp.isEmpty()) {
            failOtpAttempt(fingerprint, "otp_not_found_or_expired");
        }

        Otp otp = optionalOtp.get();

        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            failOtpAttempt(fingerprint, "otp_expired");

        }

        if (!otp.getCode().equals(code)) {
            failOtpAttempt(fingerprint, "invalid_otp");
        }

        otp.setUsed(true);
        otpRepository.save(otp);

        // success → reset failure counter
        failureHandlerService.resetFailures(buildOtpAttemptKey(fingerprint));
    }


    private void failOtpAttempt(String fingerprint, String message) throws BadRequestException {
        failureHandlerService.handleFailure(buildOtpAttemptKey(fingerprint), FailureContext.OTP);
        throw new BadRequestException(getMessage(message));
    }

    private String buildOtpRequestKey(String fingerprint) {
        return "otp:requests:" + fingerprint;
    }

    private String buildOtpAttemptKey(String fingerprint) {
        return "otp:attempts:" + fingerprint;
    }

    private String generateOtpCode() {
//        return String.format("%04d", (int)(Math.random() * 10000));
        return "0000";
    }
}