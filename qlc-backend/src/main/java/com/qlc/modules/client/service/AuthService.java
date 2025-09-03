package com.qlc.modules.client.service;

import com.fasterxml.jackson.core.type.TypeReference;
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
import com.qlc.modules.shared.service.OtpService;
import com.qlc.modules.shared.service.security.BlockService;
import com.qlc.modules.shared.service.security.FailureContext;
import com.qlc.modules.shared.service.security.FailureHandlerService;
import com.qlc.general.enums.BlockedScope;
import com.qlc.general.enums.OtpType;
import com.qlc.general.enums.UserType;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
import java.util.Map;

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
//        String nationalId = request.getNationalId();

        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT,fingerprint);

        // only one account per device
        if (clientRepository.existsByDeviceFingerprintAndDeletedAtIsNull(fingerprint)) {
            throw new BadRequestException(getMessage("account_already_existed"));
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        Client client = Client.builder()
//                .fullName(request.getFullName())
                .password(encodedPassword)
//                .nationalId(request.getNationalId())
                .phoneNumber(request.getPhoneNumber())
                .status(ClientStatus.PENDING)
                .deviceFingerprint(fingerprint)
                .isComplete(false)
                .profileReviewStatus(ProfileReviewStatus.PENDING)
                .build();

        client = clientRepository.save(client);

//        String token = jwtService.generateToken(client, false);

        otpService.sendOtp(request.getPhoneNumber(),client.getId(), UserType.CLIENT,fingerprint, OtpType.REGISTRATION, getMessage("otp.sent"));
        ClientDTO clientDTO = clientMapper.toDto(client);

        eventPublisher.publishEvent(new ClientRegisteredEvent(this, client ));

        return new AuthResponse(null, clientDTO);
    }

    public Client getUserByUsername(String username){
        return clientRepository.findByPhoneNumberAndDeletedAtIsNull(username)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("client.not_found")));
    }

    public AuthResponse verifyOtp(Client client,String code, OtpType otpType, String fingerprint) throws BadRequestException {

        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT,fingerprint);
        blockService.checkBlocked(BlockedScope.NATIONAL_ID, client.getNationalId());

        if (client.getStatus().equals(ClientStatus.ACTIVE_NO_PACKAGE_SENT) && otpType.equals(OtpType.REGISTRATION)){

            failureHandlerService.handleFailure(fingerprint, FailureContext.OTP_REQUEST, getMessage("user_already_registered"));

        }

        verifyOtpAndActivate(client, code, fingerprint);

        String token = jwtService.generateToken(client, false);

        return loginResponse(client, token);

    }

    @Transactional
    protected void verifyOtpAndActivate(Client client, String code, String fingerprint) throws BadRequestException {
        otpService.verifyOtp(client.getPhoneNumber(), code, fingerprint);

        if(client.getStatus().equals(ClientStatus.PENDING)) {
            client.setStatus(ClientStatus.ACTIVE_NO_PACKAGE_SENT);
        }
        client.setDeviceFingerprint(fingerprint);
        client.setTempDeviceFingerprint(null);
        clientRepository.save(client);
        redisCacheService.put("client:currentDevice:" + client.getId(), fingerprint, Duration.ofDays(SAVED_DAYS_DEVICE_FINGERPRINT));

    }


    public AuthResponse login(LoginRequest request, String fingerprint) throws BadRequestException {

        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT, fingerprint);


        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getPhoneNumber(), request.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            failureHandlerService.resetFailures(fingerprint);
        } catch (Exception ex) {
            failureHandlerService.handleFailure(fingerprint, FailureContext.LOGIN, false);
            throw ex;
        }

        // Fetch client once authentication succeeded
        Client client = clientRepository.findByPhoneNumberAndDeletedAtIsNull(request.getPhoneNumber())
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("client.not_found")));

        blockService.checkBlocked(BlockedScope.NATIONAL_ID, client.getNationalId());

        // check if device has changed
        String cachedDeviceId = redisCacheService.get("client:currentDevice:" + client.getId(), new TypeReference<String>() {});
        if (cachedDeviceId != null && !cachedDeviceId.equals(fingerprint)) {
            client.setTempDeviceFingerprint(fingerprint);
            clientRepository.save(client);

            otpService.sendOtp(client.getPhoneNumber(), client.getId(), UserType.CLIENT, fingerprint, OtpType.LOGIN, getMessage("new_device.otp_verification_required"));
            throw new BadRequestException(getMessage("new_device.otp_verification_required"));
        }

        // save new device as current
        redisCacheService.put("client:currentDevice:" + client.getId(), fingerprint, Duration.ofDays(SAVED_DAYS_DEVICE_FINGERPRINT));


        String token = jwtService.generateToken(client, false);

        return loginResponse(client, token);
    }

    public AuthResponse loginResponse(Client client, String token){
        ClientDTO clientDTO = clientMapper.toDto(client);

        return new AuthResponse(token, clientDTO);

    }
    public void logout(HttpServletRequest request, HttpServletResponse response, String token) {
        // Blacklist the access token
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

            failureHandlerService.handleFailure(fingerprint, FailureContext.OTP_REQUEST, getMessage("user_already_registered"));

        }
        otpService.sendOtp(client.getPhoneNumber(), client.getId(), UserType.CLIENT, fingerprint, otpType, getMessage("otp.sent"));
    }

    public String extractUsername(String token, UserType type) {
        return jwtService.extractUsername(token, type);
    }


    public void updateFcmToken(String fcmToken, String token) {
        String username = jwtService.extractUsername(token, UserType.CLIENT);

        Client client = clientRepository.findByPhoneNumberAndDeletedAtIsNull(username)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("client.not_found")));

        client.setFcmToken(fcmToken);
        clientRepository.save(client);

    }

}
