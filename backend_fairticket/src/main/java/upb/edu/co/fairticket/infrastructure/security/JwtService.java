package upb.edu.co.fairticket.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    @Value("${token.signing-key}")
    private String signingKey;

    @Value("${token.ttl-ms}")
    private long ttlMs;

    public String generateToken(UUID userId, String role) {
        Date now = new Date();
        return Jwts.builder()
            .subject(userId.toString())
            .claim("userRole", role)
            .issuedAt(now)
            .expiration(new Date(now.getTime() + ttlMs))
            .signWith(key())
            .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parser()
            .verifyWith(key())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public UUID extractUserId(String token) {
        return UUID.fromString(extractClaims(token).getSubject());
    }

    public String extractRole(String token) {
        return extractClaims(token).get("userRole", String.class);
    }

    public boolean isTokenValid(String token) {
        try {
            return extractClaims(token).getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    private SecretKey key() {
        return Keys.hmacShaKeyFor(signingKey.getBytes());
    }
}
