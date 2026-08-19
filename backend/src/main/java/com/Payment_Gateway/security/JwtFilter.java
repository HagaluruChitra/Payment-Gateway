package com.Payment_Gateway.security;

import java.io.IOException;

import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.Payment_Gateway.exception.InvalidJwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    private final MerchantDetailsService merchantDetailsService;

    public JwtFilter(
            JwtService jwtService,
            MerchantDetailsService merchantDetailsService) {

        this.jwtService = jwtService;
        this.merchantDetailsService = merchantDetailsService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();

        return path.startsWith("/api/auth/")
                || ("/api/merchants".equals(path)
                && "POST".equalsIgnoreCase(request.getMethod()))
                || "/error".equals(path);
    }

    @Override
    protected void doFilterInternal(

            @NonNull HttpServletRequest request,

            @NonNull HttpServletResponse response,

            @NonNull FilterChain filterChain)

            throws ServletException, IOException {

        try {

            final String authHeader =
                    request.getHeader("Authorization");

            if (authHeader == null ||
                    !authHeader.startsWith("Bearer ")) {

                filterChain.doFilter(request, response);
                return;
            }

            String jwt = authHeader.substring(7);

            String email = jwtService.extractEmail(jwt);

            if (email != null &&
                    SecurityContextHolder.getContext()
                            .getAuthentication() == null) {

                UserDetails userDetails =
                        merchantDetailsService
                                .loadUserByUsername(email);

                if (jwtService.isTokenValid(
                        jwt,
                        ((MerchantDetails) userDetails)
                                .getMerchant())) {

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(

                                    userDetails,

                                    null,

                                    userDetails.getAuthorities());

                    authToken.setDetails(

                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request));

                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(authToken);
                }
            }

            filterChain.doFilter(request, response);

        } catch (InvalidJwtException | UsernameNotFoundException ex) {

            SecurityContextHolder.clearContext();
            throw new InvalidJwtException("Invalid or expired JWT token.");
        }
    }
}
