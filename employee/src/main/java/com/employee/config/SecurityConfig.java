package com.employee.config;


import com.employee.general.constants.RouteConstants;
import com.employee.infrastructure.middleware.employee.EmployeeRequestGuard;
import com.employee.infrastructure.service.JwtService;
import com.employee.infrastructure.service.TokenBlacklistService;
import com.employee.modules.employee.service.EmployeeDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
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
    private EmployeeDetailsService employeeDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }



    @Bean("employeeAuthenticationManager")
    public AuthenticationManager employeeAuthenticationManager(AuthenticationConfiguration authenticationConfiguration,
                                                               EmployeeDetailsService employeeDetailsService) throws Exception {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(employeeDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(provider);
    }



    @Bean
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
                                RouteConstants.EmployeeAuth.VERIFY_OTP,
                                RouteConstants.EmployeeAuth.RESET_PASSWORD,
                                RouteConstants.EmployeeAuth.REFRESH_TOKEN
                                ).permitAll()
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
