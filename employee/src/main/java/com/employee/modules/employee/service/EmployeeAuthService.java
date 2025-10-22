package com.employee.modules.employee.service;

import com.employee.general.exception.RefreshTokenException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.employee.general.constants.Constants;
import com.employee.general.enums.BlockedScope;
import com.employee.general.enums.OtpType;
import com.employee.general.enums.UserType;
import com.employee.general.exception.DeviceChangedException;
import com.employee.general.exception.UnauthorizedException;
import com.employee.infrastructure.service.JwtService;
import com.employee.infrastructure.service.RedisCacheService;
import com.employee.infrastructure.service.TokenBlacklistService;
import com.employee.modules.employee.dto.request.EmployeeLoginRequest;
import com.employee.modules.employee.dto.response.EmployeeAuthResponse;
import com.employee.modules.employee.dto.response.EmployeeDTO;
import com.employee.modules.employee.mapper.EmployeeMapper;
import com.employee.modules.employee.model.Employee;
import com.employee.modules.employee.model.EmployeeStatus;
import com.employee.modules.employee.repository.EmployeeRepository;
import com.employee.modules.shared.event.OtpRequestEvent;
import com.employee.modules.shared.service.OtpService;
import com.employee.modules.shared.service.security.BlockService;
import com.employee.modules.shared.service.security.FailureContext;
import com.employee.modules.shared.service.security.FailureHandlerService;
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
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Date;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Service
public class EmployeeAuthService {


    private final EmployeeRepository employeeRepository;
    private final OtpService otpService;
    private final JwtService jwtService;

    private final EmployeeMapper employeeMapper;
    private final TokenBlacklistService tokenBlacklistService;
    private final RedisCacheService redisCacheService;
    private final BlockService blockService;
    private final FailureHandlerService failureHandlerService;
    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    @Qualifier("employeeAuthenticationManager")
    private AuthenticationManager authenticationManager;

    @Value(Constants.SAVED_DAYS_DEVICE_FINGERPRINT)
    private int SAVED_DAYS_DEVICE_FINGERPRINT;

    public EmployeeAuthService(EmployeeRepository employeeRepository, OtpService otpService, JwtService jwtService, EmployeeMapper employeeMapper, TokenBlacklistService tokenBlacklistService, RedisCacheService redisCacheService, BlockService blockService, FailureHandlerService failureHandlerService, ApplicationEventPublisher eventPublisher) {
        this.employeeRepository = employeeRepository;
        this.otpService = otpService;
        this.jwtService = jwtService;
        this.employeeMapper = employeeMapper;
        this.tokenBlacklistService = tokenBlacklistService;
        this.redisCacheService = redisCacheService;
        this.blockService = blockService;
        this.failureHandlerService = failureHandlerService;
        this.eventPublisher = eventPublisher;

    }

    public Employee getUserByUsername(String username){
        return employeeRepository.findByPhoneNumberAndDeletedAtIsNull(username)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("employee.not_found")));
    }

    public EmployeeAuthResponse verifyOtp(Employee employee, String code, OtpType otpType, String fingerprint) throws BadRequestException {

        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT,fingerprint);
        blockService.checkBlocked(BlockedScope.NATIONAL_ID, employee.getNationalId());

        if (employee.getStatus().equals(EmployeeStatus.ACTIVE) && otpType.equals(OtpType.REGISTRATION)){

            failureHandlerService.handleFailure(fingerprint, FailureContext.OTP_REQUEST, getMessage("user_already_registered"), true);

        }

        verifyOtpAndActivate(employee, code, fingerprint,otpType);

        String token;

        if (otpType == OtpType.PASSWORD_RESET) {
            token = jwtService.generateResetToken(employee);
        } else {
            token = jwtService.generateToken(employee, false);
        }
        String refreshToken = jwtService.generateToken(employee, true);

        storeTokens(token, refreshToken, fingerprint, employee.getId());

        return loginResponse(employee, token,refreshToken);

    }

    @Transactional
    protected void verifyOtpAndActivate(Employee employee, String code, String fingerprint, OtpType otpType) throws BadRequestException {
        otpService.verifyOtp(employee.getPhoneNumber(), code, fingerprint, otpType);
        String oldFingerprint = employee.getDeviceFingerprint();

        if(employee.getStatus().equals(EmployeeStatus.PENDING)) {
            employee.setStatus(EmployeeStatus.ACTIVE);
        }
        employee.setDeviceFingerprint(fingerprint);
        employee.setPhoneNumberVerified(true);

        employee.setTempDeviceFingerprint(null);
        employeeRepository.save(employee);


        if (oldFingerprint != null && !oldFingerprint.equals(fingerprint)) {
            invalidateTokensForFingerprint(employee.getId(), oldFingerprint);
        }
        redisCacheService.put("employee:currentDevice:" + employee.getId(), fingerprint, Duration.ofDays(SAVED_DAYS_DEVICE_FINGERPRINT));

    }


    public EmployeeAuthResponse login(EmployeeLoginRequest request, String fingerprint) throws BadRequestException {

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

        // Fetch client once authentication succeeded
        Employee employee = employeeRepository.findByPhoneNumberAndDeletedAtIsNull(request.getPhoneNumber())
                .orElseThrow(() -> new UsernameNotFoundException(getMessage("employee.not_found")));

        blockService.checkBlocked(BlockedScope.NATIONAL_ID, employee.getNationalId());


        if (request.getFcmToken() != null && !request.getFcmToken().isBlank()) {
            employee.setFcmToken(request.getFcmToken());
            employeeRepository.save(employee);

        }
        if (employee.getStatus().equals(EmployeeStatus.PENDING)){

            eventPublisher.publishEvent(new OtpRequestEvent(this,
                    request.getPhoneNumber(),employee.getId(), UserType.EMPLOYEE,fingerprint, OtpType.LOGIN, getMessage("otp.sent"), false));

//            otpService.sendOtp(request.getPhoneNumber(),employee.getId(), UserType.EMPLOYEE,fingerprint, OtpType.LOGIN, getMessage("otp.sent"), false);
            return loginResponse(employee, null, null);

        }

        // check if device has changed
        String cachedDeviceId = redisCacheService.get("employee:currentDevice:" + employee.getId(), new TypeReference<String>() {});
        if (cachedDeviceId != null && !cachedDeviceId.equals(fingerprint)) {
            employee.setTempDeviceFingerprint(fingerprint);
            employeeRepository.save(employee);

            eventPublisher.publishEvent(new OtpRequestEvent(this,
                    request.getPhoneNumber(),employee.getId(), UserType.EMPLOYEE,fingerprint, OtpType.LOGIN, getMessage("new_device.otp_verification_required"), false));

//            otpService.sendOtp(employee.getPhoneNumber(), employee.getId(), UserType.EMPLOYEE, fingerprint, OtpType.LOGIN, getMessage("new_device.otp_verification_required"), false);
            throw new DeviceChangedException(getMessage("new_device.otp_verification_required"));

        }


        // save new device as current
        redisCacheService.put("employee:currentDevice:" + employee.getId(), fingerprint, Duration.ofDays(SAVED_DAYS_DEVICE_FINGERPRINT));

        failureHandlerService.resetFailures(fingerprint);

        String token = jwtService.generateToken(employee, false);
        String refreshToken = jwtService.generateToken(employee, true);

        storeTokens(token, refreshToken, fingerprint, employee.getId());

        return loginResponse(employee, token, refreshToken);
    }

    public EmployeeAuthResponse loginResponse(Employee employee, String token, String refreshToken){
        EmployeeDTO employeeDTO = employeeMapper.toDto(employee);

        return new EmployeeAuthResponse(token, employeeDTO, refreshToken);

    }
    public void logout(String accessToken, String refreshToken) {
        blacklistToken(accessToken);
        blacklistToken(refreshToken);

    }

    private void blacklistToken(String token) {
        Date expirationDate = jwtService.extractExpiration(token, UserType.EMPLOYEE);
        long expirationMillis = expirationDate.getTime();
        long ttl = expirationMillis - System.currentTimeMillis();

        if (ttl > 0) {
            tokenBlacklistService.blacklistToken(token, ttl);
        }
    }

    public void resendCode(String username, String fingerprint, OtpType otpType) {
        blockService.checkBlocked(BlockedScope.DEVICE_FINGERPRINT,fingerprint);

        Employee employee = employeeRepository.findByPhoneNumberAndDeletedAtIsNull(username)
                .orElseThrow(() -> new EntityNotFoundException(getMessage("employee.not_found")));

        blockService.checkBlocked(BlockedScope.NATIONAL_ID, employee.getNationalId());

        if (employee.getStatus().equals(EmployeeStatus.ACTIVE) && otpType.equals(OtpType.REGISTRATION)){

            failureHandlerService.handleFailure(fingerprint, FailureContext.OTP_REQUEST, getMessage("user_already_registered"), true);

        }

        eventPublisher.publishEvent(new OtpRequestEvent(this,
                employee.getPhoneNumber(),employee.getId(), UserType.EMPLOYEE,fingerprint, otpType, getMessage("otp.sent"), false));

//        otpService.sendOtp(employee.getPhoneNumber(), employee.getId(), UserType.EMPLOYEE, fingerprint, otpType, getMessage("otp.sent"), false);
    }

    public String extractUsername(String token, UserType type) {
        return jwtService.extractUsername(token, type);
    }


    public void updateFcmToken(String fcmToken, Employee employee) {

        employee.setFcmToken(fcmToken);
        employeeRepository.save(employee);

    }

    public EmployeeAuthResponse refreshToken(String refreshToken){
        if (tokenBlacklistService.isTokenBlacklisted(refreshToken)) {
            throw new RefreshTokenException("Refresh token is blacklisted or expired");
        }

        String username = extractUsername(refreshToken, UserType.EMPLOYEE);
        Employee employee = employeeRepository.findByPhoneNumberAndDeletedAtIsNull(username)
                .orElseThrow(() -> new RefreshTokenException(getMessage("employee.not_found")));


        if (!jwtService.isTokenValid(refreshToken, employee, UserType.EMPLOYEE)
                || !jwtService.isRefreshToken(refreshToken, UserType.EMPLOYEE)){
            throw new RefreshTokenException("token expired or invalid");
        }

        String token =  jwtService.generateToken(employee, false);

        return loginResponse(employee, token, null);

    }

    private void invalidateTokensForFingerprint(Long employeeId, String fingerprint) {
        String accessKey = "employee:tokens:" + employeeId + ":" + fingerprint;
        String refreshKey = "employee:refreshTokens:" + employeeId + ":" + fingerprint;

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

    private void storeTokens(String token, String refreshToken, String fingerprint, Long employeeId) {
        redisCacheService.put("employee:tokens:" + employeeId + ":" + fingerprint, token, jwtService.tokenExpiresMinutes());
        redisCacheService.put("employee:refreshTokens:" + employeeId + ":" + fingerprint, refreshToken, jwtService.refreshTokenExpiryDays());

    }
}
