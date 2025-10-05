package com.employee.modules.shared.service;

import com.employee.general.constants.Constants;
import com.employee.general.enums.*;
import com.employee.general.exception.CustomException;
import com.employee.infrastructure.service.SmsService;
import com.employee.modules.shared.model.Otp;
import com.employee.modules.shared.repository.OtpRepository;
import com.employee.modules.shared.service.security.BlockService;
import com.employee.modules.shared.service.security.FailureContext;
import com.employee.modules.shared.service.security.FailureHandlerService;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Service
public class OtpService {

    private final OtpRepository otpRepository;
    private final SmsService smsService;

    private final BlockService blockService;
    private final FailureHandlerService failureHandlerService;

    @Value(Constants.OTP_DEFAULT_EXPIRATION_MINUTES)
    private int otpExpiryMinutes;

    public OtpService(OtpRepository otpRepository, SmsService smsService, BlockService blockService, FailureHandlerService failureHandlerService) {
        this.otpRepository = otpRepository;
        this.smsService = smsService;
        this.blockService = blockService;
        this.failureHandlerService = failureHandlerService;
    }


    public void sendOtp(String phone, Long userId, UserType userType, String fingerprint, OtpType otpType, String message, boolean throwError) {
        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT, fingerprint);


        LocalDateTime expiresAt = LocalDateTime.ofInstant(
                Instant.now().plus(Duration.ofMinutes(otpExpiryMinutes)),
                ZoneId.systemDefault()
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

        failureHandlerService.handleFailure(fingerprint, FailureContext.OTP_REQUEST, message,throwError);

    }

    public void sendOtp(String phone, Long userId, UserType userType, String fingerprint, OtpType otpType, Long relatedId, String message) {
        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT, fingerprint);


        LocalDateTime expiresAt = LocalDateTime.ofInstant(
                Instant.now().plus(Duration.ofMinutes(otpExpiryMinutes)),
                ZoneId.systemDefault()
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
                .relatedId(relatedId)
                .relatedType(OTPRelatedType.PACKAGE)
                .build();

        otpRepository.save(otp);
        smsService.sendOtp(phone, code); // your custom SMS sender

        failureHandlerService.handleFailure(fingerprint, FailureContext.OTP_REQUEST, getMessage("otp.sent"), false);

    }

    public void verifyOtp(String phone, String code, String fingerprint, OtpType otpType) throws BadRequestException {
//        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT, fingerprint);

        Optional<Otp> optionalOtp = otpRepository
                .findTopByPhoneAndTypeAndIsUsedFalseOrderByCreatedAtDesc(phone, otpType);

        if (optionalOtp.isEmpty()) {
            failOtpAttempt(fingerprint, "otp_not_found_or_expired");
            throw new CustomException(getMessage("otp_not_found_or_expired"));
        }

        Otp otp = optionalOtp.orElseThrow(() -> new CustomException("otp_not_found_or_expired"));


        if (!otp.getCode().equals(code)) {
            failOtpAttempt(fingerprint  , "invalid_otp" );
            throw new CustomException(getMessage("invalid_otp"));
        }

        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            failOtpAttempt(fingerprint , "otp_expired");
            throw new CustomException(getMessage("otp_expired"));
        }


        otp.setUsed(true);
        otpRepository.save(otp);

        // success → reset failure counter
        failureHandlerService.resetFailures(fingerprint);
    }


    public void verifyOtp(String phone, String code, OTPRelatedType otpRelatedType, Long relatedId, String fingerprint) throws BadRequestException {

        Optional<Otp> optionalOtp = otpRepository
                .findTopByPhoneAndRelatedTypeAndRelatedIdAndIsUsedFalseOrderByCreatedAtDesc(phone, otpRelatedType, relatedId);

        if (optionalOtp.isEmpty()) {
            failOtpAttempt(fingerprint, "otp_not_found_or_expired");
            return;
        }

        Otp otp = optionalOtp.orElseThrow(() -> new CustomException("otp_not_found_or_expired"));


        if (!otp.getCode().equals(code)) {
            failOtpAttempt(fingerprint  , "invalid_otp" );
            throw new CustomException(getMessage("invalid_otp"));
        }

        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            failOtpAttempt(fingerprint , "otp_expired");
            throw new CustomException(getMessage("otp_expired"));
        }



        otp.setUsed(true);
        otpRepository.save(otp);

        // success → reset failure counter
        failureHandlerService.resetFailures(fingerprint);
    }


    private void failOtpAttempt(String fingerprint, String message) throws BadRequestException {
        failureHandlerService.handleFailure(fingerprint, FailureContext.OTP, getMessage(message), true);
    }

//    private String buildOtpRequestKey(String fingerprint) {
//        return "otp:requests:" + fingerprint;
//    }
//
//    private String buildOtpAttemptKey(String fingerprint) {
//        return "otp:attempts:" + fingerprint;
//    }

    private String generateOtpCode() {
//        return String.format("%06d", (int)(Math.random() * 1000000));
        return "000000";
    }
}