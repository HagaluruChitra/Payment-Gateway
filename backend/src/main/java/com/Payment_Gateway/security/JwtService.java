package com.Payment_Gateway.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Objects;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.Payment_Gateway.entity.Merchant;
import com.Payment_Gateway.exception.InvalidJwtException;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final Key signingKey;

    private final long expirationMillis;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expirationMillis) {

        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("JWT secret must not be blank.");
        }

        if (expirationMillis <= 0) {
            throw new IllegalArgumentException(
                    "JWT expiration must be greater than zero.");
        }

        this.signingKey =
                Keys.hmacShaKeyFor(
                        secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMillis = expirationMillis;
    }

    public String generateToken(Merchant merchant) {
        validateMerchant(merchant);

        Date now = new Date();

        return Jwts.builder()
                .setSubject(merchant.getEmail())
                .claim("merchantId", merchant.getId())
                .claim("businessName", merchant.getBusinessName())
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expirationMillis))
                .signWith(signingKey)
                .compact();
    }

    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, Merchant merchant) {
        validateMerchant(merchant);

        String email = extractEmail(token);

        return email != null
                && email.equals(merchant.getEmail())
                && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        Date expiration = extractClaim(token, Claims::getExpiration);
        return expiration.before(new Date());
    }

    private <T> T extractClaim(
            String token,
            Function<Claims, T> claimsResolver) {

        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(signingKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claimsResolver.apply(claims);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidJwtException("Invalid or expired JWT token.");
        }
    }

    private void validateMerchant(Merchant merchant) {
        if (merchant == null) {
            throw new IllegalArgumentException("Merchant must not be null.");
        }

        if (merchant.getEmail() == null || merchant.getEmail().isBlank()) {
            throw new IllegalArgumentException(
                    "Merchant email must not be blank.");
        }

        Objects.requireNonNull(
                merchant.getId(),
                "Merchant id must not be null.");
    }
}
