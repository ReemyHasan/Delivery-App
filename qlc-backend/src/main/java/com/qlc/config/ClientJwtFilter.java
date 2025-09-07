package com.qlc.config;

import com.qlc.general.exception.InvalidTokenException;
import com.qlc.infrastructure.middleware.client.ClientRequestGuard;
import com.qlc.infrastructure.service.JwtService;
import com.qlc.infrastructure.service.TokenBlacklistService;
import com.qlc.modules.client.service.ClientDetailsService;
import com.qlc.general.enums.UserType;
import com.qlc.general.exception.UserBlockedException;
import com.qlc.modules.shared.service.AuthUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

import static com.qlc.general.utils.PublicFunctions.getMessage;

@Qualifier("clientFilter")
public class ClientJwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final ClientDetailsService clientDetailsService;
    private final TokenBlacklistService tokenBlacklistService;
    private final List<ClientRequestGuard> clientRequestGuards;

    public ClientJwtFilter(JwtService jwtService,
                           ClientDetailsService clientDetailsService,
                           TokenBlacklistService tokenBlacklistService,
                           List<ClientRequestGuard> clientRequestGuards) {
        this.jwtService = jwtService;
        this.clientDetailsService = clientDetailsService;
        this.tokenBlacklistService = tokenBlacklistService;
        this.clientRequestGuards = clientRequestGuards;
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
                throw new AccessDeniedException(getMessage("login.not_allowed"));
            }

            if (jwtService.isTokenExpired(jwt, UserType.CLIENT)) {
                throw new InvalidTokenException(getMessage("token.expired"));
            }

            final String username = jwtService.extractUsername(jwt, UserType.CLIENT);
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = clientDetailsService.loadUserByUsername(username);

                if (!jwtService.isTokenValid(jwt, userDetails, UserType.CLIENT)) {
                    throw new InvalidTokenException(getMessage("token.invalid"));
                }

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);

                for (ClientRequestGuard guard : clientRequestGuards) {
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