package com.tunisign.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Duration;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private static final Duration TOKEN_VALIDITY = Duration.ofHours(24);
    // A development fallback lets the application start locally. Set JWT_SECRET to a unique Base64-encoded 256-bit key in production.
    private static final String DEVELOPMENT_SECRET = "VHVuaVNpZ24tZGV2LXNlY3JldC1rZXktMzItYnl0ZXMtbWluaW11bSE=";

    private final SecretKey signingKey;

    public JwtService(@Value("${JWT_SECRET:" + DEVELOPMENT_SECRET + "}") String jwtSecret) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    public String generateToken(UserDetails userDetails) {
        Date now = new Date();
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(now)
                .expiration(Date.from(now.toInstant().plus(TOKEN_VALIDITY)))
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        return userDetails.getUsername().equals(extractUsername(token))
                && extractAllClaims(token).getExpiration().after(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
