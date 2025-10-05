package com.employee.config;

import com.employee.infrastructure.service.LocalComponents.JsonMessageSource;
import com.employee.infrastructure.service.LocalComponents.UserLocaleResolver;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;

@Configuration
public class LocaleConfig {
    @Bean
    public LocaleResolver localeResolver(UserLocaleResolver resolver) {
        return resolver;
    }

    @Bean
    public MessageSource messageSource(JsonMessageSource jsonMessageSource) {
        return jsonMessageSource;
    }
}