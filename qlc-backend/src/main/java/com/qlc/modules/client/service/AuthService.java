package com.qlc.modules.client.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.qlc.general.exception.DeviceChangedException;
import com.qlc.general.exception.RefreshTokenException;
import com.qlc.general.exception.UnauthorizedException;
import com.qlc.infrastructure.service.JwtService;
import com.qlc.infrastructure.service.RedisCacheService;
import com.qlc.infrastructure.service.TokenBlacklistService;
import com.qlc.modules.client.dto.request.LoginRequest;
import com.qlc.modules.client.dto.request.RegisterRequest;
import com.qlc.modules.client.dto.response.AuthResponse;
import com.qlc.modules.client.dto.response.ClientDTO;
import com.qlc.modules.client.event.ClientRegisteredEvent;
import com.qlc.modules.client.mapper.ClientMapper;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.client.model.ClientStatus;
import com.qlc.modules.client.model.ProfileReviewStatus;
import com.qlc.modules.client.repository.ClientRepository;
import com.qlc.general.constants.Constants;
import com.qlc.modules.shared.event.OtpRequestEvent;
import com.qlc.modules.shared.service.OtpService;
import com.qlc.modules.shared.service.security.BlockService;
import com.qlc.modules.shared.service.security.FailureContext;
import com.qlc.modules.shared.service.security.FailureHandlerService;
import com.qlc.general.enums.BlockedScope;
import com.qlc.general.enums.OtpType;
import com.qlc.general.enums.UserType;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Date;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Service
public class AuthService {


    private final ClientRepository clientRepository;
    private final OtpService otpService;

    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    private final ClientMapper clientMapper;
    private final TokenBlacklistService tokenBlacklistService;
    private final RedisCacheService redisCacheService;
    private final BlockService blockService;
    private final FailureHandlerService failureHandlerService;
    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    @Qualifier("clientAuthenticationManager")
    private AuthenticationManager authenticationManager;

    @Value(Constants.SAVED_DAYS_DEVICE_FINGERPRINT)
    private int SAVED_DAYS_DEVICE_FINGERPRINT;

    public AuthService(ClientRepository clientRepository, OtpService otpService, PasswordEncoder passwordEncoder, JwtService jwtService, ClientMapper clientMapper, TokenBlacklistService tokenBlacklistService, RedisCacheService redisCacheService, BlockService blockService, FailureHandlerService failureHandlerService, ApplicationEventPublisher eventPublisher) {
        this.clientRepository = clientRepository;
        this.otpService = otpService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.clientMapper = clientMapper;
        this.tokenBlacklistService = tokenBlacklistService;
        this.redisCacheService = redisCacheService;
        this.blockService = blockService;
        this.failureHandlerService = failureHandlerService;
        this.eventPublisher = eventPublisher;
    }


    @Transactional
    public AuthResponse register(RegisterRequest request, String fingerprint) throws BadRequestException {

        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT,fingerprint);

        if (clientRepository.existsByDeviceFingerprintAndDeletedAtIsNull(fingerprint)) {
            throw new BadRequestException(getMessage("account_already_existed"));
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        Client client = Client.builder()
                .password(encodedPassword)
                .phoneNumber(request.getPhoneNumber())
                .status(ClientStatus.PENDING)
                .deviceFingerprint(fingerprint)
                .isComplete(false)
                .isPhoneNumberVerified(false)
                .profileReviewStatus(ProfileReviewStatus.PENDING)
                .fcmToken((request.getFcmToken() != null && !request.getFcmToken().isBlank()) ? request.getFcmToken() : null)
                .build();

        client = clientRepository.save(client);

        eventPublisher.publishEvent(new OtpRequestEvent(this,
                request.getPhoneNumber(),client.getId(), UserType.CLIENT,fingerprint, OtpType.REGISTRATION, getMessage("otp.sent"), false));


//        otpService.sendOtp(request.getPhoneNumber(),client.getId(), UserType.CLIENT,fingerprint, OtpType.REGISTRATION, getMessage("otp.sent"), false);
        ClientDTO clientDTO = clientMapper.toDto(client);

        eventPublisher.publishEvent(new ClientRegisteredEvent(this, client ));

        return new AuthResponse(null, clientDTO, null);
    }

    public Client getUserByUsername(String username){
        return clientRepository.findByPhoneNumberAndDeletedAtIsNull(username)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("client.not_found")));
    }

    public AuthResponse verifyOtp(Client client,String code, OtpType otpType, String fingerprint) throws BadRequestException {

        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT, fingerprint);
        blockService.checkBlocked(BlockedScope.NATIONAL_ID, client.getNationalId());

        if ((client.getStatus().equals(ClientStatus.ACTIVE_NO_PACKAGE_SENT) ||
                client.getStatus().equals(ClientStatus.ACTIVE)
        ) && otpType.equals(OtpType.REGISTRATION)) {

            failureHandlerService.handleFailure(fingerprint, FailureContext.OTP_REQUEST, getMessage("user_already_registered"), true);

        }
        verifyOtpAndActivate(client, code, fingerprint, otpType);

        String token;
        String refreshToken;

        if (otpType == OtpType.PASSWORD_RESET) {
            token = jwtService.generateResetToken(client);
            refreshToken = jwtService.generateToken(client, true);

        } else {
            token = jwtService.generateToken(client, false);
            refreshToken = jwtService.generateToken(client, true);

        }

        storeTokens(token, refreshToken, fingerprint, client.getId());

        return loginResponse(client, token, refreshToken);

    }

    @Transactional
    protected void verifyOtpAndActivate(Client client, String code, String fingerprint, OtpType otpType) throws BadRequestException {
        otpService.verifyOtp(client.getPhoneNumber(), code, fingerprint, otpType);

        String oldFingerprint = client.getDeviceFingerprint();

        if(client.getStatus().equals(ClientStatus.PENDING)) {
            client.setStatus(ClientStatus.ACTIVE_NO_PACKAGE_SENT);
        }
        client.setDeviceFingerprint(fingerprint);
        client.setTempDeviceFingerprint(null);
        client.setPhoneNumberVerified(true);
        clientRepository.save(client);

        if (oldFingerprint != null && !oldFingerprint.equals(fingerprint)) {
            invalidateTokensForFingerprint(client.getId(), oldFingerprint);
        }
        redisCacheService.put("client:currentDevice:" + client.getId(), fingerprint, Duration.ofDays(SAVED_DAYS_DEVICE_FINGERPRINT));

    }


    public AuthResponse login(LoginRequest request, String fingerprint) throws BadRequestException {

        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT, fingerprint);


        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getPhoneNumber(), request.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }  catch (BadCredentialsException ex) {
            failureHandlerService.handleFailure(fingerprint, FailureContext.LOGIN,"", false);
            throw new BadRequestException(getMessage("login.invalid_credentials"));
        } catch (Exception ex) {
            throw new BadRequestException(getMessage("login.failed"));
        }

        Client client = clientRepository.findByPhoneNumberAndDeletedAtIsNull(request.getPhoneNumber())
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("client.not_found")));

        blockService.checkBlocked(BlockedScope.NATIONAL_ID, client.getNationalId());

        if (request.getFcmToken() != null && !request.getFcmToken().isBlank()) {
            System.out.println("request.getFcmToken(): "+request.getFcmToken());
            client.setFcmToken(request.getFcmToken());
            clientRepository.save(client);

        }
        if (client.getStatus().equals(ClientStatus.PENDING)){
            eventPublisher.publishEvent(new OtpRequestEvent(this,
                    request.getPhoneNumber(),client.getId(), UserType.CLIENT,fingerprint, OtpType.LOGIN, getMessage("otp.sent"), false));


//            otpService.sendOtp(request.getPhoneNumber(),client.getId(), UserType.CLIENT,fingerprint, OtpType.LOGIN, getMessage("otp.sent"), false);
            return loginResponse(client, null, null);

        }

        String cachedDeviceId = redisCacheService.get("client:currentDevice:" + client.getId(), new TypeReference<String>() {});
        if (cachedDeviceId != null && !cachedDeviceId.equals(fingerprint)) {
            client.setTempDeviceFingerprint(fingerprint);
            clientRepository.save(client);

            eventPublisher.publishEvent(new OtpRequestEvent(this,
                    request.getPhoneNumber(),client.getId(), UserType.CLIENT,fingerprint, OtpType.LOGIN, getMessage("new_device.otp_verification_required"), false));



//            otpService.sendOtp(client.getPhoneNumber(), client.getId(), UserType.CLIENT, fingerprint, OtpType.LOGIN, getMessage("new_device.otp_verification_required"), false);
            throw new DeviceChangedException(getMessage("new_device.otp_verification_required"));

        }




        redisCacheService.put("client:currentDevice:" + client.getId(), fingerprint, Duration.ofDays(SAVED_DAYS_DEVICE_FINGERPRINT));

        failureHandlerService.resetFailures(fingerprint);

        String token = jwtService.generateToken(client, false);
        String refreshToken = jwtService.generateToken(client, true);

        storeTokens(token, refreshToken, fingerprint, client.getId());
        return loginResponse(client, token, refreshToken);
    }

    public AuthResponse loginResponse(Client client, String token, String refreshToken){
        ClientDTO clientDTO = clientMapper.toDto(client);

        return new AuthResponse(token, clientDTO, refreshToken);

    }

    public void logout(String accessToken, String refreshToken) {
        blacklistToken(accessToken);
        blacklistToken(refreshToken);

    }

    private void blacklistToken(String token) {
        Date expirationDate = jwtService.extractExpiration(token, UserType.CLIENT);
        long expirationMillis = expirationDate.getTime();
        long ttl = expirationMillis - System.currentTimeMillis();

        if (ttl > 0) {
            tokenBlacklistService.blacklistToken(token, ttl);
        }
    }


    public void resendCode(String username, String fingerprint, OtpType otpType) {
        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT,fingerprint);

        Client client = clientRepository.findByPhoneNumberAndDeletedAtIsNull(username)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("client.not_found")));

        blockService.checkBlocked(BlockedScope.NATIONAL_ID, client.getNationalId());

        if (client.getStatus().equals(ClientStatus.ACTIVE) && otpType.equals(OtpType.REGISTRATION)){

            failureHandlerService.handleFailure(fingerprint, FailureContext.OTP_REQUEST, getMessage("user_already_registered"), true);

        }


        eventPublisher.publishEvent(new OtpRequestEvent(this,
                client.getPhoneNumber(),client.getId(), UserType.CLIENT,fingerprint, otpType, getMessage("otp.sent"), true));

//        otpService.sendOtp(client.getPhoneNumber(), client.getId(), UserType.CLIENT, fingerprint, otpType, getMessage("otp.sent"), true);
    }

    public String extractUsername(String token, UserType type) {
        return jwtService.extractUsername(token, type);
    }


    public void updateFcmToken(String fcmToken, Client client) {

        client.setFcmToken(fcmToken);
        clientRepository.save(client);

    }

    public AuthResponse refreshToken(String refreshToken){

        if (tokenBlacklistService.isTokenBlacklisted(refreshToken)) {
            throw new RefreshTokenException("Refresh token is blacklisted or expired");
        }

        String username = extractUsername(refreshToken, UserType.CLIENT);
        Client client = clientRepository.findByPhoneNumberAndDeletedAtIsNull(username)
                .orElseThrow(() -> new RefreshTokenException(getMessage("client.not_found")));

        if (!jwtService.isTokenValid(refreshToken, client, UserType.CLIENT)
            || !jwtService.isRefreshToken(refreshToken, UserType.CLIENT)){
            throw new RefreshTokenException("token expired or invalid");
        }

        String token =  jwtService.generateToken(client, false);

        return loginResponse(client, token, null);

    }

    private void invalidateTokensForFingerprint(Long clientId, String fingerprint) {
        String accessKey = "client:tokens:" + clientId + ":" + fingerprint;
        String refreshKey = "client:refreshTokens:" + clientId + ":" + fingerprint;

        String oldAccess = redisCacheService.get(accessKey, new TypeReference<String>() {});
        String oldRefresh = redisCacheService.get(refreshKey, new TypeReference<String>() {});

        if (oldAccess != null) {
            blacklistToken(oldAccess);
            redisCacheService.evict(accessKey);
        }
        if (oldRefresh != null) {
            blacklistToken(oldRefresh);
            redisCacheService.evict(refreshKey);
        }
    }

    private void storeTokens(String token, String refreshToken, String fingerprint, Long clientId) {
        redisCacheService.put("client:tokens:" + clientId + ":" + fingerprint, token, jwtService.tokenExpiresMinutes());
        redisCacheService.put("client:refreshTokens:" + clientId + ":" + fingerprint, refreshToken, jwtService.refreshTokenExpiryDays());

    }
}
