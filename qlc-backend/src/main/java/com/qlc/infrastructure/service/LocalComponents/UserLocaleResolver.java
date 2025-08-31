package com.qlc.infrastructure.service.LocalComponents;

import com.fasterxml.jackson.core.type.TypeReference;
import com.qlc.infrastructure.service.RedisCacheService;
import com.qlc.modules.client.model.Client;
import com.qlc.general.enums.Language;
import com.qlc.modules.shared.service.AuthUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;
import org.springframework.lang.Nullable;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

@Component
public class UserLocaleResolver extends AcceptHeaderLocaleResolver {

    private static final Locale DEFAULT_LOCALE = Locale.ENGLISH;
    private static final Duration CACHE_TTL = Duration.ofDays(30);

    @Autowired
    private RedisCacheService redisCacheService;

    private Locale resolveUserLocale(AuthUser user) {
        String cacheKey = "user_lang:" + user.getId();

        Language effectiveLang = redisCacheService.get(cacheKey, new TypeReference<Language>() {});

        // if no cache and user is Client → take from user profile
        if (effectiveLang == null && user instanceof Client client) {
            effectiveLang = client.getPreferredLanguage();
            if (effectiveLang != null) {
                redisCacheService.put(cacheKey, effectiveLang, CACHE_TTL);
            }
        }

        if (user instanceof Client client && effectiveLang != null) {
            Language preferred = client.getPreferredLanguage();
            if (preferred != null && !preferred.equals(effectiveLang)) {
                redisCacheService.put(cacheKey, preferred, CACHE_TTL);
                effectiveLang = preferred;
            }
        }

        return effectiveLang != null
                ? Locale.forLanguageTag(effectiveLang.name().toLowerCase())
                : DEFAULT_LOCALE;
    }

    private Locale resolveFromHeader(@Nullable HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        String headerLang = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        if (headerLang == null || headerLang.isBlank()) {
            return null;
        }
        List<Locale> supportedLocales = List.of(
                Locale.ENGLISH,
                Locale.forLanguageTag(Language.AR.name()),
                Locale.forLanguageTag(Language.DE.name())
        );

        return Locale.lookup(Locale.LanguageRange.parse(headerLang), supportedLocales);

    }

    @Override
    public Locale resolveLocale(@Nullable HttpServletRequest request) {

        Locale headerLocale = resolveFromHeader(request);
        if (headerLocale != null) {
            return headerLocale;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthUser user) {
            return resolveUserLocale(user);
        }

        return DEFAULT_LOCALE;


    }
}