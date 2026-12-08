package com.fm.onlinestore.auth.services;

import java.util.Date;

import javax.crypto.SecretKey;

import com.fm.onlinestore.users.entities.Role;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

public class Jwt {
    private final Claims claims;
    private final SecretKey secretKey;

    public Jwt(Claims claims, SecretKey secretKey) {
        this.claims = claims;
        this.secretKey = secretKey;
    }

    public boolean isExpired() {
        return claims.getExpiration().before(new Date());
    }

    public Long getUserId() {
        return Long.valueOf(claims.getSubject());
    }

    public String getEmail() {
        return claims.get("email", String.class);
    }

    public String getName() {
        return claims.get("name", String.class);
    }

    public Role getRole() {
        return Role.valueOf(claims.get("role", String.class));
    }

    // False for tokens without a type claim.
    public boolean isOfType(TokenType type) {
        return type.name().equals(claims.get("type", String.class));
    }

    public String toString() {
        return Jwts.builder()
                .claims(claims).signWith(secretKey).compact();
    }

}
