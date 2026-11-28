package com.example.ticketreservation.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expirationMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms}") long expirationMs) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (!secret.isEmpty() && (bytes.length < 48 || bytes.length > 63)) {
            throw new IllegalArgumentException("JWT_SECRET must be 48 to 63 UTF-8 bytes");
        }
        key = secret.isEmpty() ? Keys.secretKeyFor(SignatureAlgorithm.HS384) : Keys.hmacShaKeyFor(bytes);
        this.expirationMs = expirationMs;
    }

    public String issue(String username) {
        long now = System.currentTimeMillis();
        return Jwts.builder().setSubject(username).setIssuedAt(new Date(now))
                .setExpiration(new Date(now + expirationMs)).signWith(key, SignatureAlgorithm.HS384).compact();
    }

    public String username(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject();
    }

    public long expirationMs() {
        return expirationMs;
    }
}
