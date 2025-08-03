package com.qlc.config;


import com.qlc.modules.shared.constants.RouteConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain clientSecurityFilterChain(HttpSecurity http,ClientJwtFilter clientJwtFilter) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .csrf(AbstractHttpConfigurer::disable)
                .securityMatcher(RouteConstants.API+"/client/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(RouteConstants.CLientAuth.LOGIN,
                                RouteConstants.CLientAuth.REGISTER,
                                RouteConstants.CLientAuth.RESEND_VERIFY_OTP,
                                RouteConstants.CLientAuth.VERIFY_OTP).permitAll()
                        .anyRequest().hasRole("CLIENT")
                )
                .addFilterBefore(clientJwtFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }

//    @Bean
//    @Order(2)
//    public SecurityFilterChain employeeSecurityFilterChain(HttpSecurity http,EmployeeJwtFilter employeeJwtFilter) throws Exception {
//        http
//                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
//
//                .csrf(AbstractHttpConfigurer::disable)
//                .securityMatcher(RouteConstants.API+"/employee/**")
////                .authorizeHttpRequests(auth -> auth
////                        .requestMatchers(RouteConstants.CLientAuth.LOGIN,
////                                RouteConstants.CLientAuth.REGISTER,
////                                RouteConstants.CLientAuth.REQUEST_RESET_PASSWORD,
////                                RouteConstants.CLientAuth.VERIFY_RESET_PASSWORD,
////                                RouteConstants.CLientAuth.REFRESH_TOKEN).permitAll()
////                        .anyRequest().hasRole("EMPLOYEE")
////                )
//                .addFilterBefore(employeeJwtFilter, UsernamePasswordAuthenticationFilter.class)
//                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
//        return http.build();
//    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*")); // or List.of("*") if needed
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
