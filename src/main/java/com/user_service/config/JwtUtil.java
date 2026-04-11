package com.user_service.config;

import com.user_service.model.User;
import com.user_service.service.RedisService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private static final String SECRET_KEY = "N8f$2KxP9qL@7vD#EwR6T!YHcZJmA4S0";
    private static final long ACCESS_TOKEN_VALIDITY = 1000L * 60 * 60;
    private static final long REFRESH_TOKEN_VALIDITY = 1000L * 60 * 60 * 24 * 7;

    @Autowired
    RedisService redisService;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(User user) {
        return buildToken(user, "access", ACCESS_TOKEN_VALIDITY);
    }

    public String generateRefreshToken(User user) {
        return buildToken(user, "refresh", REFRESH_TOKEN_VALIDITY);
    }

    private String buildToken(User user, String tokenType, long validityInMillis) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("id", user.getId())
                .claim("name", user.getUsername())
                .claim("email", user.getEmail())
                .claim("tokenType", tokenType)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + validityInMillis))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateToken(User user) {
        return generateAccessToken(user);
    }

    public String extractUsername(String token) {
        return extractClaims(token).getId();
    }

    public boolean isRefreshToken(String userId,String token) {
        return redisService.isValid(userId,token);
    }

    public boolean isValidRefreshToken(String userId, String token) {
        try {
            return isRefreshToken(userId,token);
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    private Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
