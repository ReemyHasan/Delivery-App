package com.qlc.general.utils;

import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@Component
public class PublicFunctions {


    private static MessageSource messageSource;

    @Autowired
    public PublicFunctions(MessageSource messageSource) {
        PublicFunctions.messageSource = messageSource;
    }

    static public boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    static public String camelToSnake(String str) {
        return str.replaceAll("([a-z])([A-Z]+)", "$1_$2").toLowerCase();
    }

    public static String getMessage(String key, Object... args) {
        return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
    }


    public static String generateFingerprint(String deviceId, String osVersion, String screenSize,String id) {
        String raw = deviceId + ":" + osVersion + ":" + screenSize+ ":" + id;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hash error", e);
        }

    }

    public static void validateHeaders(String deviceId, String osVersion, String screenSize) throws BadRequestException {
        if (isBlank(deviceId) || isBlank(osVersion) || isBlank(screenSize)) {
            throw new BadRequestException(getMessage("missing_or_empty_required_headers"));
        }
    }

    public static Double toDouble(Float value) {
        return value == null ? 0.0 : value.doubleValue(); // or throw exception if required
    }

    public static Float safeFloat(Float value) {
        return value == null ? 0.0f : value;
    }
}
