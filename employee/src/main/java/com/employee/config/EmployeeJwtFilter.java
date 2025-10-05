package com.employee.config;

import com.employee.general.enums.UserType;
import com.employee.general.exception.InvalidTokenException;
import com.employee.general.exception.UserBlockedException;
import com.employee.infrastructure.middleware.employee.EmployeeRequestGuard;
import com.employee.infrastructure.service.JwtService;
import com.employee.infrastructure.service.TokenBlacklistService;
import com.employee.modules.employee.service.EmployeeDetailsService;
import com.employee.modules.shared.service.AuthUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

import static com.employee.general.utils.PublicFunctions.getMessage;

@Qualifier("employeeFilter")
public class EmployeeJwtFilter extends OncePerRequestFilter {


    private final JwtService jwtService;
    private final EmployeeDetailsService employeeDetailsService;
    private final TokenBlacklistService tokenBlacklistService;
    private final List<EmployeeRequestGuard> employeeRequestGuards;

    public EmployeeJwtFilter(JwtService jwtService, EmployeeDetailsService employeeDetailsService, TokenBlacklistService tokenBlacklistService, List<EmployeeRequestGuard> employeeRequestGuards) {
        this.jwtService = jwtService;
        this.employeeDetailsService = employeeDetailsService;
        this.tokenBlacklistService = tokenBlacklistService;
        this.employeeRequestGuards = employeeRequestGuards;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws IOException {
        try {
            String path = request.getRequestURI();

            final String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            final String jwt = authHeader.substring(7);

            if (tokenBlacklistService.isTokenBlacklisted(jwt)) {
                throw new AccessDeniedException("login.notAllowed");
            }

            if (jwtService.isTokenExpired(jwt, UserType.EMPLOYEE)) {
                throw new InvalidTokenException(getMessage("token.expired"));
            }

            final String username = jwtService.extractUsername(jwt, UserType.EMPLOYEE);
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = employeeDetailsService.loadUserByUsername(username);

                if (!jwtService.isTokenValid(jwt, userDetails, UserType.EMPLOYEE)) {
                    throw new InvalidTokenException(getMessage("token.invalid"));
                }

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);

                for (EmployeeRequestGuard guard : employeeRequestGuards) {
                    guard.check((AuthUser) userDetails, path);
                }
            }

            filterChain.doFilter(request, response);
        } catch (UserBlockedException ex) {
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, getMessage("user.banned"));
        }  catch (InvalidTokenException | AccessDeniedException ex) {
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, ex.getMessage());
        } catch (RedisConnectionFailureException ex) {
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Connection Error");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
    }

    private void sendErrorResponse(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"success\": false, \"message\": \"" + message + "\", \"data\": null}");
    }
}