package com.employee.infrastructure.service.LocalComponents;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.employee.general.enums.Language;
import jakarta.annotation.PostConstruct;
import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.NoSuchMessageException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Component
public class JsonMessageSource implements MessageSource {

    private final Map<Locale, Map<String, String>> messages = new HashMap<>();

    @PostConstruct
    public void loadMessages() throws IOException {
        loadLocaleMessages(Locale.ENGLISH, "messages_en.json");
        loadLocaleMessages(Locale.forLanguageTag(Language.AR.name()), "messages_ar.json");
        loadLocaleMessages(Locale.forLanguageTag(Language.DE.name()), "messages_de.json");
    }

    private void loadLocaleMessages(Locale locale, String filename) throws IOException {
        InputStream is = getClass().getClassLoader().getResourceAsStream("i18n/" + filename);
        if (is == null) return;
        ObjectMapper mapper = new ObjectMapper();
        Map<String, String> map = mapper.readValue(is, new TypeReference<>() {});
        messages.put(locale, map);
    }

    @Override
    public String getMessage(String code, Object[] args, String defaultMessage, Locale locale) {
        Map<String, String> localized = messages.getOrDefault(locale, messages.get(Locale.ENGLISH));
        return localized.getOrDefault(code, defaultMessage != null ? defaultMessage : code);
    }

    @Override
    public String getMessage(String code, Object[] args, Locale locale) throws NoSuchMessageException {
        return Objects.requireNonNull(getMessage(code, args, null, locale));
    }

    @Override
    public String getMessage(MessageSourceResolvable resolvable, Locale locale) throws NoSuchMessageException {
        for (String code : Objects.requireNonNull(resolvable.getCodes())) {
            String message = getMessage(code, resolvable.getArguments(), locale);
            if (message != null) return message;
        }
        return Objects.requireNonNull(resolvable.getDefaultMessage());
    }
}