package com.qlc.config;


import com.qlc.general.constants.RouteConstants;
import com.qlc.infrastructure.middleware.client.ClientRequestGuard;
import com.qlc.infrastructure.middleware.employee.EmployeeRequestGuard;
import com.qlc.infrastructure.service.JwtService;
import com.qlc.infrastructure.service.TokenBlacklistService;
import com.qlc.modules.client.service.ClientDetailsService;
import com.qlc.modules.employee.service.EmployeeDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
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
    @Autowired
    private ClientDetailsService clientDetailsService;

    @Autowired
    private EmployeeDetailsService employeeDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }



    @Bean("clientAuthenticationManager")
    @Primary
    public AuthenticationManager clientAuthenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.userDetailsService(clientDetailsService)
                .passwordEncoder(passwordEncoder());
        return authenticationManagerBuilder.build();
    }

    @Bean("employeeAuthenticationManager")
    public AuthenticationManager employeeAuthenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.userDetailsService(employeeDetailsService)
                .passwordEncoder(passwordEncoder());
        return authenticationManagerBuilder.build();
    }


    @Bean
    @Order(0)
    public SecurityFilterChain guestSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .securityMatcher(RouteConstants.API+"/guest/**")
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain clientSecurityFilterChain(HttpSecurity http, JwtService jwtService,
                                                         ClientDetailsService clientDetailsService,
                                                         TokenBlacklistService tokenBlacklistService,
                                                         List<ClientRequestGuard> clientRequestGuards) throws Exception {

        ClientJwtFilter clientJwtFilter = new ClientJwtFilter(jwtService, clientDetailsService, tokenBlacklistService, clientRequestGuards);

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .csrf(AbstractHttpConfigurer::disable)
                .securityMatcher(RouteConstants.API+"/client/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(RouteConstants.CLientAuth.LOGIN,
                                RouteConstants.CLientAuth.REGISTER,
                                RouteConstants.CLientAuth.RESEND_VERIFY_OTP,
                                RouteConstants.CLientAuth.VERIFY_OTP,
                                RouteConstants.StaticData.ONBOARDING).permitAll()
                        .anyRequest().hasRole("CLIENT")
                )
                .userDetailsService(clientDetailsService)
                .addFilterBefore(clientJwtFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain employeeSecurityFilterChain(HttpSecurity http,
                                                           JwtService jwtService,
                                           EmployeeDetailsService employeeDetailsService,
                                           TokenBlacklistService tokenBlacklistService,
                                           List<EmployeeRequestGuard> employeeRequestGuards
                                           ) throws Exception {

        EmployeeJwtFilter employeeJwtFilter = new EmployeeJwtFilter(jwtService, employeeDetailsService, tokenBlacklistService, employeeRequestGuards);

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .csrf(AbstractHttpConfigurer::disable)
                .securityMatcher(RouteConstants.API+"/employee/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(RouteConstants.EmployeeAuth.LOGIN,
                                RouteConstants.EmployeeAuth.RESEND_VERIFY_OTP,
                                RouteConstants.EmployeeAuth.VERIFY_OTP).permitAll()
                        .anyRequest().hasRole("EMPLOYEE")
                )
                .userDetailsService(employeeDetailsService)
                .addFilterBefore(employeeJwtFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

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
