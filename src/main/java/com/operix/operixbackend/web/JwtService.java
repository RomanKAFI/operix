package com.operix.operixbackend.web;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.operix.operixbackend.user.Role;
import com.operix.operixbackend.user.User;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    // В реальном проде секрет лежит в ENV и длиннее
    private static final String SECRET = "replace-this-with-long-random-secret-key-1234567890";
    private static final Algorithm ALGORITHM = Algorithm.HMAC256(SECRET);

    // 15 минут для access-token
    private static final long ACCESS_TOKEN_TTL_MS = 1000L * 60 * 15;
    // 7 дней для refresh-token
    private static final long REFRESH_TOKEN_TTL_MS = 1000L * 60 * 60 * 24 * 7;

    // ===== Access token =====
    public String generateAccessToken(User user) {
        return buildToken(user, "access", ACCESS_TOKEN_TTL_MS);
    }

    // ===== Refresh token =====
    public String generateRefreshToken(User user) {
        return buildToken(user, "refresh", REFRESH_TOKEN_TTL_MS);
    }

    // Общий билдер
    private String buildToken(User user, String type, long ttlMs) {
        List<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .toList();

        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + ttlMs);

        return JWT.create()
                .withSubject(user.getEmail())
                .withClaim("id", user.getId())
                .withClaim("roles", roleNames)
                .withClaim("type", type)          // access / refresh
                .withIssuedAt(now)
                .withExpiresAt(expiresAt)
                .sign(ALGORITHM);
    }

    // Проверка access-token
    public DecodedJWT validateAccessToken(String token) {
        return validateTokenOfType(token, "access");
    }

    // Проверка refresh-token
    public DecodedJWT validateRefreshToken(String token) {
        return validateTokenOfType(token, "refresh");
    }

    private DecodedJWT validateTokenOfType(String token, String expectedType) {
        JWTVerifier verifier = JWT.require(ALGORITHM).build();
        DecodedJWT decoded = verifier.verify(token);

        String actualType = decoded.getClaim("type").asString();
        if (!expectedType.equals(actualType)) {
            throw new RuntimeException("Invalid token type: expected " + expectedType);
        }

        return decoded;
    }
}
