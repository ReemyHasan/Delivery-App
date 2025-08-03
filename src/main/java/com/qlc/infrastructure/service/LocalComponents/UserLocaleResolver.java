package com.qlc.infrastructure.service.LocalComponents;

import com.fasterxml.jackson.core.type.TypeReference;
import com.qlc.infrastructure.service.RedisCacheService;
import com.qlc.modules.client.model.Client;
import com.qlc.modules.shared.enums.Language;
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
    private static final Duration saved_duration = Duration.ofDays(30);

    @Autowired
    private RedisCacheService redisCacheService;

    @Override
    public Locale resolveLocale(@Nullable HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.getPrincipal() instanceof AuthUser user) {
            // You can cache this per user ID or token
            String cacheKey = "user_lang:" + user.getId();

            Language lang = redisCacheService.get(cacheKey,  new TypeReference<Language>() {});
            if (lang == null && user instanceof Client client) {
                lang = client.getPreferredLanguage(); // use DB-stored language
                if (lang != null) redisCacheService.put(cacheKey, lang, saved_duration); // cache it
            }

            if (lang != null) {
                return Locale.forLanguageTag(lang.name().toLowerCase());
            }
        }

        // fallback to Accept-Language header
        List<Locale> supportedLocales = List.of(
                Locale.ENGLISH,
                Locale.forLanguageTag(Language.AR.name()),
                Locale.forLanguageTag(Language.DE.name())
        );

        String headerLang = request != null ? request.getHeader(HttpHeaders.ACCEPT_LANGUAGE) : null;
        return (headerLang == null || headerLang.isBlank())
                ? DEFAULT_LOCALE
                : Locale.lookup(Locale.LanguageRange.parse(headerLang), supportedLocales);
    }
}