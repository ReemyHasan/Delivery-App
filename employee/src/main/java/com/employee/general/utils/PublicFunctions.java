package com.employee.general.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDateTime;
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

    public static String safeString(Object value) {
        return value == null ? "" : value.toString();
    }
    public static String humanReadableTime(LocalDateTime dateTime) {
        if (dateTime == null) return "Unknown";

        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(dateTime, now);

        long seconds = duration.getSeconds();

        if (seconds < 60) return "just now";
        if (seconds < 3600) return seconds / 60 + " minute" + (seconds / 60 > 1 ? "s" : "") + " ago";
        if (seconds < 86400) return seconds / 3600 + " hour" + (seconds / 3600 > 1 ? "s" : "") + " ago";
        if (seconds < 2592000) return seconds / 86400 + " day" + (seconds / 86400 > 1 ? "s" : "") + " ago";
        if (seconds < 31536000) return seconds / 2592000 + " month" + (seconds / 2592000 > 1 ? "s" : "") + " ago";

        return seconds / 31536000 + " year" + (seconds / 31536000 > 1 ? "s" : "") + " ago";
    }

    public static String reshapeArabic(String input) {
        try {
            ArabicShaping arabicShaper = new ArabicShaping(ArabicShaping.LETTERS_SHAPE);
            String shaped = arabicShaper.shape(input);
            Bidi bidi = new Bidi(shaped, Bidi.DIRECTION_RIGHT_TO_LEFT);
            return bidi.writeReordered(Bidi.DO_MIRRORING);
        } catch (ArabicShapingException e) {
            return input;
        }
    }


    public static String toJson(Object obj) {
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing to JSON", e);
        }
    }

    public static <T> T fromJson(String json, TypeReference<T> typeRef) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();

            return objectMapper.readValue(json, typeRef);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error deserializing from JSON", e);
        }
    }
//    public static <T> T fromJson(String json, Class<T> clazz) {
//        try {
//            ObjectMapper objectMapper = new ObjectMapper();
//
//            return objectMapper.readValue(json, clazz);
//        } catch (JsonProcessingException e) {
//            throw new RuntimeException("Error deserializing from JSON", e);
//        }
//    }

    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

}
