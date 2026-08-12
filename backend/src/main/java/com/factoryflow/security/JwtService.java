package com.factoryflow.security;

import com.factoryflow.exception.UnauthorizedException;
import com.factoryflow.identity.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    private static final String CLAIM_TOKEN_USE = "token_use";
    private static final String CLAIM_ROLES = "roles";

    private static final String TOKEN_USE_ACCESS = "access";
    private static final String TOKEN_USE_REFRESH = "refresh";

    private final SecretKey signingKey;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-expiration-ms}") long accessExpirationMs,
            @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs
    ) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateAccessToken(User user) {
        return buildToken(user, TOKEN_USE_ACCESS, accessExpirationMs);
    }

    public String generateRefreshToken(User user) {
        return buildToken(user, TOKEN_USE_REFRESH, refreshExpirationMs);
    }

    public long getAccessExpirationMs() {
        return accessExpirationMs;
    }

    public boolean isValidAccessToken(String token) {
        try {
            Claims claims = parse(token);
            return TOKEN_USE_ACCESS.equals(claims.get(CLAIM_TOKEN_USE, String.class));
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    public String getUsernameFromAccessToken(String token) {
        try {
            Claims claims = parse(token);

            if (!TOKEN_USE_ACCESS.equals(claims.get(CLAIM_TOKEN_USE, String.class))) {
                throw new UnauthorizedException("Invalid access token.");
            }

            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException exception) {
            throw new UnauthorizedException("Access token is invalid or expired.");
        }
    }

    public String getUsernameFromRefreshToken(String token) {
        try {
            Claims claims = parse(token);

            if (!TOKEN_USE_REFRESH.equals(claims.get(CLAIM_TOKEN_USE, String.class))) {
                throw new UnauthorizedException("Invalid refresh token.");
            }

            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException exception) {
            throw new UnauthorizedException("Refresh token is invalid or expired.");
        }
    }

    private String buildToken(User user, String tokenUse, long expirationMs) {
        Instant now = Instant.now();

        List<String> roles = user.getRoles()
                .stream()
                .map(role -> role.getName().name())
                .toList();

        return Jwts.builder()
                .subject(user.getUsername())
                .claim(CLAIM_ROLES, roles)
                .claim(CLAIM_TOKEN_USE, tokenUse)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expirationMs)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}