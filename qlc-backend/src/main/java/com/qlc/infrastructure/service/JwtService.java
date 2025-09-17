package com.qlc.infrastructure.service;


import com.qlc.general.enums.UserType;
import com.qlc.modules.shared.service.AuthUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.employee_secret}")
    private String EMPLOYEE_SECRET ;

    @Value("${jwt.client_secret}")
    private String CLIENT_SECRET;


    @Value("${jwt.token.expires}")
    private Long jwtExpiresMinutes;

    @Value("${jwt.token.reset-expiry}")
    private Long resetTokenExpiryMinutes;

    @Value("${jwt.token.refresh-token-days}")
    private Double refreshTokenExpiryDays;

    public Duration tokenExpiresMinutes(){
        return Duration.ofMillis(jwtExpiresMinutes * 60 * 1000);
    }

    public Duration refreshTokenExpiryDays(){
        return Duration.ofMillis((long)(refreshTokenExpiryDays * 24 * 60 * 60 * 1000));
    }
    public String generateToken(AuthUser user, boolean isRefreshToken) {

//        long refreshTokenExpiration = Duration.ofDays(refreshTokenExpiryDays).toMillis();
        long refreshTokenExpiration = Duration.ofMillis((long)(refreshTokenExpiryDays * 24 * 60 * 60 * 1000)).toMillis();

        long expiresToken = jwtExpiresMinutes * 60 * 1000;

        Date issuedAtDate = new Date(System.currentTimeMillis());
        Date expirationDate = new Date(System.currentTimeMillis() + (isRefreshToken?refreshTokenExpiration:expiresToken));
        JwtBuilder builder = Jwts.builder()
                .subject(user.getUsername())
                .claim("id", user.getId())
                .claim("type", user.getType())
                .claim("phone_number", user.getUsername())
                .claim("status", user.getCurrentStatus())
                .claim("refresh",isRefreshToken)
                .issuedAt(issuedAtDate)
                .expiration(expirationDate) // 1 day
                .signWith(getSignInKey(user.getType()));

        return builder.compact();

    }


    private SecretKey getSignInKey(UserType type) {
        String secret = (type == UserType.EMPLOYEE) ? EMPLOYEE_SECRET : CLIENT_SECRET;
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }


    public String extractUsername(String token, UserType type) {
        return extractClaim(token, Claims::getSubject,type);
    }

    public String extractPhoneNumber(String token, UserType type) {
        return extractClaim(token, claims -> claims.get("phone_number", String.class),type);
    }
    public Long extractID(String token, UserType type) {
        return extractClaim(token, claims -> claims.get("id", Long.class),type);
    }

    public String extractStatus(String token, UserType type) {
        return extractClaim(token, claims -> claims.get("status", String.class),type);
    }
    public String extractUserType(String token, UserType type) {
        return extractClaim(token, claims -> claims.get("type", String.class),type);
    }
    public Date extractExpiration(String token, UserType type) {
        return extractClaim(token, Claims::getExpiration,type);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver, UserType type) {
        final Claims claims = extractAllClaims(token,type);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token, UserType type) {

        return Jwts.parser().verifyWith(getSignInKey(type))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenExpired(String token, UserType type) {
        Date expiration = extractExpiration(token,type);
        return expiration != null && expiration.before(new Date());
    }

    public boolean isTokenValid(String token, UserDetails user, UserType type) {
        final String username = extractUsername(token,type);
        return (username.equals(user.getUsername()) && !isTokenExpired(token,type));
    }

    public boolean isRefreshToken(String token, UserType type) {
        return Boolean.TRUE.equals(extractAllClaims(token, type).get("refresh", Boolean.class));
    }


    public String generateResetToken(AuthUser user) {
        Date issuedAtDate = new Date(System.currentTimeMillis());
        long expiresToken = resetTokenExpiryMinutes * 60 * 1000;

        Date expirationDate = new Date(System.currentTimeMillis() + expiresToken);

        return Jwts.builder()
                .subject(user.getUsername())
                .claim("id", user.getId())
                .claim("type", user.getType())
                .claim("phone_number", user.getUsername())
                .claim("resetPassword", true)
                .issuedAt(issuedAtDate)
                .expiration(expirationDate)
                .signWith(getSignInKey(user.getType()))
                .compact();
    }

    public boolean hasResetPasswordFlag(String token, UserType type) {
        Claims claims = extractAllClaims(token, type);
        return Boolean.TRUE.equals(claims.get("resetPassword"));
    }

}
