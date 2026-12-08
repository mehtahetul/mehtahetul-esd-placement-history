package com.hetul.esd_final_project.security;

import com.hetul.esd_final_project.entity.Employee;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/** Creates and validates the JWT that the frontend sends as "Authorization: Bearer <token>". */
@Component
public class JwtHelper {

    private final SecretKey key;
    private final long expirationMs;

    public JwtHelper(@Value("${app.jwt.secret}") String base64Secret,
                     @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
        this.expirationMs = expirationMs;
    }

    /** subject = employee email, plus role and name claims (role is informational; the server re-reads it from DB). */
    public String generateToken(Employee employee) {
        Date now = new Date();
        return Jwts.builder()
                .subject(employee.getEmail())
                .claim("role", employee.getRole().name())
                .claim("name", employee.getFullName())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(key)
                .compact();
    }

    /**
     * Verifies signature + expiry and returns the email (subject).
     * @throws io.jsonwebtoken.ExpiredJwtException if the token has expired
     * @throws JwtException                         if the token is invalid / tampered
     */
    public String extractEmail(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
