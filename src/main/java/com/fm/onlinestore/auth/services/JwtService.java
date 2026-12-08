package com.fm.onlinestore.auth.services;

import java.util.Date;

import org.springframework.stereotype.Service;

import com.fm.onlinestore.auth.config.JwtConfig;
import com.fm.onlinestore.users.entities.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class JwtService {

    private final JwtConfig jwtConfig;

    public Jwt generateAccessToken(User user) {
        final Long TOKEN_EXPIRATION_MILLIS = jwtConfig.getAccessTokenExpiration() * 1000;

        return createJwtToken(user, TokenType.ACCESS, TOKEN_EXPIRATION_MILLIS);
    }

    public Jwt generateRefreshToken(User user) {
        final Long REFRESH_TOKEN_EXPIRATION_MILLIS = jwtConfig.getRefreshTokenExpiration() * 1000;

        return createJwtToken(user, TokenType.REFRESH, REFRESH_TOKEN_EXPIRATION_MILLIS);
    }

    public Jwt parseToken(String token) {
        try {
            Claims claims = extractClaimsFromToken(token);
            return new Jwt(claims, jwtConfig.getSecretKey());
        } catch (JwtException e) {
            return null;
        }
    }

    private Jwt createJwtToken(User user, TokenType type, Long expirationInMillis) {
        var claims = Jwts.claims()
                .subject(user.getId().toString())
                .add("name", user.getName())
                .add("email", user.getEmail())
                .add("role", user.getRole())
                .add("type", type.name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationInMillis))
                .build();

        return new Jwt(claims, jwtConfig.getSecretKey());
    }

    private Claims extractClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(jwtConfig.getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
